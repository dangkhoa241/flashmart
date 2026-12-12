import http from 'k6/http';
import { Counter } from 'k6/metrics';

const BASE = 'http://localhost:8080/api/events';

// custom counters
const ticketsSold = new Counter('tickets_sold');   // 200
const soldOut = new Counter('sold_out');           // 409
const otherErrors = new Counter('other_errors');   // anything else

export const options = {
    scenarios: {
        flash_sale: {
            executor: 'shared-iterations', // workers share a pool of attempts
            vus: 200,                      // 200 concurrent buyers at any moment
            iterations: 1000,              // 1,000 buy attempts in total
            maxDuration: '1m',
        },
    },
};

// runs ONCE before the test: create a fresh event with 100 seats
export function setup() {
    const res = http.post(BASE, JSON.stringify({
        name: 'Load Test Concert',
        totalSeats: 100,
        startsAt: '2026-12-31T20:00:00Z',
    }), { headers: { 'Content-Type': 'application/json' } });
    return { eventId: res.json('id') };   // passed to every virtual user
}

// what EACH virtual user does
export default function (data) {
    const res = http.post(`${BASE}/${data.eventId}/buy`, null, {
        headers: { 'X-User-Id': `user-${__VU}-${__ITER}` },
    });
    if (res.status === 201) ticketsSold.add(1);
    else if (res.status === 409) soldOut.add(1);
    else otherErrors.add(1);
}

// runs ONCE after the test: check what the database says
export function teardown(data) {
    const event = http.get(`${BASE}/${data.eventId}`).json();
    console.log(`DB says: ${event.availableSeats} seats left of ${event.totalSeats}`);
}
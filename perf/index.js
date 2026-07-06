import http from 'k6/http';
import { Rate } from 'k6/metrics';

const failureRate = new Rate('failed_requests');

const BASE_URL = __ENV.BASE_URL || 'http://localhost:8080';

export function test_books_endpoints() {
    if (Math.random() < 0.5) {
        const payload = JSON.stringify({
            title: `Book ${Math.floor(Math.random() * 1000000)}`,
            author: `Author ${Math.floor(Math.random() * 1000)}`,
        });
        const res = http.post(`${BASE_URL}/books`, payload, {
            headers: { 'Content-Type': 'application/json' },
        });
        failureRate.add(res.status !== 201);
    } else {
        const res = http.get(`${BASE_URL}/books`);
        failureRate.add(res.status !== 200);
    }
}

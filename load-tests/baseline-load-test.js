/**
 * Baseline API Load & Performance Benchmark Suite
 * Target: FaceSym AI Web Application Backend
 * Configuration: 100 Concurrent Virtual Users for 60 Seconds
 */

const http = require('http');
const https = require('https');
const { URL } = require('url');
const path = require('path');
const fs = require('fs');

// Load Test Configuration
const TARGET_URL = process.env.TARGET_URL || 'http://localhost:3000/api/scans';
const CONCURRENT_USERS = parseInt(process.env.VIRTUAL_USERS || '100', 10);
const DURATION_SECONDS = parseInt(process.env.DURATION || '60', 10);

console.log('===================================================================');
console.log('   FaceSym AI Backend - 100 Virtual Users Baseline Load Test       ');
console.log(`   Target Endpoint : ${TARGET_URL}`);
console.log(`   Concurrent VUs   : ${CONCURRENT_USERS} Virtual Users`);
console.log(`   Duration         : ${DURATION_SECONDS} Seconds (1 Minute)`);
console.log('===================================================================\n');

let autocannon;
try {
    autocannon = require('autocannon');
} catch (e) {
    autocannon = null;
}

if (autocannon) {
    // Run using autocannon library
    const instance = autocannon({
        url: TARGET_URL,
        connections: CONCURRENT_USERS,
        duration: DURATION_SECONDS,
        pipelining: 1,
        headers: {
            'content-type': 'application/json'
        }
    }, (err, result) => {
        if (err) {
            console.error('Error executing load test:', err);
            return;
        }
        printResults(formatAutocannonResult(result));
    });

    autocannon.track(instance, { renderProgressBar: true });
} else {
    // High-performance Native Load Test Engine Fallback
    runNativeLoadTest();
}

function runNativeLoadTest() {
    const targetUrlParsed = new URL(TARGET_URL);
    const client = targetUrlParsed.protocol === 'https:' ? https : http;

    const latencies = [];
    let completedRequests = 0;
    let successfulRequests = 0;
    let failedRequests = 0;
    let totalBytesTransferred = 0;
    const statusCodes = {};

    const startTime = Date.now();
    const endTime = startTime + (DURATION_SECONDS * 1000);
    let isActive = true;

    console.log(`[INFO] Starting native high-concurrency load engine (${CONCURRENT_USERS} VUs)...`);

    // Worker routine for each virtual user
    async function virtualUserWorker() {
        while (Date.now() < endTime && isActive) {
            const reqStart = Date.now();
            await new Promise((resolve) => {
                const req = client.request(TARGET_URL, {
                    method: 'GET',
                    headers: { 'User-Agent': 'FaceSym-LoadTester/1.0' },
                    timeout: 5000
                }, (res) => {
                    let bytes = 0;
                    res.on('data', (chunk) => { bytes += chunk.length; });
                    res.on('end', () => {
                        const latency = Date.now() - reqStart;
                        latencies.push(latency);
                        completedRequests++;
                        totalBytesTransferred += bytes;

                        const status = res.statusCode;
                        statusCodes[status] = (statusCodes[status] || 0) + 1;
                        if (status >= 200 && status < 400) successfulRequests++;
                        else failedRequests++;

                        resolve();
                    });
                });

                req.on('error', () => {
                    completedRequests++;
                    failedRequests++;
                    resolve();
                });

                req.end();
            });
        }
    }

    // Launch worker pool
    const workers = [];
    for (let i = 0; i < CONCURRENT_USERS; i++) {
        workers.push(virtualUserWorker());
    }

    // Progress reporter timer
    const progressInterval = setInterval(() => {
        const elapsedSec = ((Date.now() - startTime) / 1000).toFixed(1);
        const currentRps = (completedRequests / (elapsedSec || 1)).toFixed(1);
        process.stdout.write(`\r⏱️ Progress: ${elapsedSec}s / ${DURATION_SECONDS}s | Requests: ${completedRequests} | Current RPS: ${currentRps} req/sec `);
    }, 1000);

    Promise.all(workers).then(() => {
        clearInterval(progressInterval);
        const totalDurationSec = (Date.now() - startTime) / 1000;
        
        latencies.sort((a, b) => a - b);
        const minLatency = latencies.length ? latencies[0] : 0;
        const maxLatency = latencies.length ? latencies[latencies.length - 1] : 0;
        const avgLatency = latencies.length ? (latencies.reduce((a, b) => a + b, 0) / latencies.length) : 0;
        
        const p50 = latencies[Math.floor(latencies.length * 0.50)] || 0;
        const p90 = latencies[Math.floor(latencies.length * 0.90)] || 0;
        const p99 = latencies[Math.floor(latencies.length * 0.99)] || 0;

        const formatted = {
            targetUrl: TARGET_URL,
            virtualUsers: CONCURRENT_USERS,
            durationSec: totalDurationSec.toFixed(2),
            totalRequests: completedRequests,
            successfulRequests,
            failedRequests,
            rps: (completedRequests / totalDurationSec).toFixed(1),
            throughputMB: (totalBytesTransferred / (1024 * 1024)).toFixed(2),
            latency: {
                min: minLatency,
                max: maxLatency,
                avg: parseFloat(avgLatency.toFixed(1)),
                p50,
                p90,
                p99
            },
            statusCodes
        };

        printResults(formatted);
    });
}

function formatAutocannonResult(res) {
    return {
        targetUrl: res.url,
        virtualUsers: res.connections,
        durationSec: res.duration,
        totalRequests: res.requests.total,
        successfulRequests: (res['2xx'] || 0) + (res['3xx'] || 0),
        failedRequests: (res['4xx'] || 0) + (res['5xx'] || 0) + (res.non2xx || 0),
        rps: res.requests.average.toFixed(1),
        throughputMB: (res.throughput.total / (1024 * 1024)).toFixed(2),
        latency: {
            min: res.latency.min,
            max: res.latency.max,
            avg: res.latency.average.toFixed(1),
            p50: res.latency.p50,
            p90: res.latency.p90,
            p99: res.latency.p99
        },
        statusCodes: { '2xx': res['2xx'], '4xx': res['4xx'], '5xx': res['5xx'] }
    };
}

function printResults(res) {
    console.log('\n\n===================================================================');
    console.log('                 BASELINE LOAD TEST RESULTS                        ');
    console.log('===================================================================');
    console.log(` Target Endpoint       : ${res.targetUrl}`);
    console.log(` Concurrent VUs        : ${res.virtualUsers} Virtual Users`);
    console.log(` Execution Duration    : ${res.durationSec} seconds`);
    console.log(` Total Requests Sent   : ${res.totalRequests.toLocaleString()}`);
    console.log(` Requests / Sec (RPS)  : ${res.rps} req/sec 🚀`);
    console.log(` Total Data Transfer   : ${res.throughputMB} MB`);
    console.log('-------------------------------------------------------------------');
    console.log(' RESPONSE TIME METRICS (Latency):');
    console.log(`   • Minimum Latency   : ${res.latency.min} ms`);
    console.log(`   • Average Latency   : ${res.latency.avg} ms`);
    console.log(`   • Maximum Latency   : ${res.latency.max} ms`);
    console.log(`   • P50 (50th Percentile): ${res.latency.p50} ms`);
    console.log(`   • P90 (90th Percentile): ${res.latency.p90} ms`);
    console.log(`   • P99 (99th Percentile): ${res.latency.p99} ms`);
    console.log('===================================================================\n');

    // Save benchmark output to JSON for report generator
    const jsonPath = path.join(__dirname, 'load_test_results.json');
    fs.writeFileSync(jsonPath, JSON.stringify(res, null, 2));
    console.log(`[INFO] Load test benchmark dataset saved to: ${jsonPath}`);
}

# C99 final native N250 capacity proof
Exact mod bc46e8dc83c9d5984937f48285f6f20f0fbd67aa352afdf8cde6cb323524db8b; unchanged native QA fa87183096581c61dceccb84dc413546bad03db68b8a5193f517211e0c77bdfd; fresh fixed seed, 2CPU, G1, 1200MiB heap; exclusive all4 native slots.
- 250/250 real active actors with 601 min native entity tick delta, 600 contiguous server tick samples, 225 moved. No foreign mobs, minimum relative floor Y2.0; 22 cow outcomes/successes, no zombie shade demonstrated.
- Mean 9.459477ms, p95 14.168500ms, p99 18.389405ms, max 43.182038ms, zero ticks >50/100ms, GC2/46ms (0.81%).
- Peak sampled heap 1043.5MiB/1200MiB = 86.96%; measured heap minimum 369.5MiB and final 987.5MiB. Strict optional500 gate fails peak>900MiB. No N500.
- Native required tests2/2, EXIT0. Same-harness prior measurements C90/C92/C94 in JSON: isolated capacity runs, not randomized ABBA; no causal claim that C99 improved performance or memory. CPU tails good in this exact synthetic mixed workload, heap is higher than previous samples.

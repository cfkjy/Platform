/**
 * 静舍自习室预约接口压力测试（Node 20+，无需额外依赖）
 *
 * 用法：
 *   node scripts/stress-test.js
 *   BASE_URL=http://localhost:8080 CONCURRENCY=20 TOTAL=100 node scripts/stress-test.js
 */
const BASE = process.env.BASE_URL || 'http://localhost:8080'
const CONCURRENCY = Number(process.env.CONCURRENCY || 20)
const TOTAL = Number(process.env.TOTAL || 100)

function futureDate(offsetDays) {
  const d = new Date()
  d.setDate(d.getDate() + offsetDays)
  const p = n => String(n).padStart(2, '0')
  return `${d.getFullYear()}-${p(d.getMonth() + 1)}-${p(d.getDate())}`
}

async function login() {
  const res = await fetch(`${BASE}/user/user/login`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ code: 'loadtest' })
  })
  const body = await res.json()
  if (body.code !== 1) {
    throw new Error(`登录失败: ${JSON.stringify(body)}`)
  }
  return body.data.token
}

async function createReservation(token, item) {
  const startedAt = performance.now()
  let code = -1
  let msg = ''
  try {
    const res = await fetch(`${BASE}/user/reservation`, {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
        authentication: token
      },
      body: JSON.stringify(item),
      signal: AbortSignal.timeout(10000)
    })
    const body = await res.json()
    code = body.code
    msg = body.msg || ''
  } catch (error) {
    msg = error.message
  }
  return { ms: performance.now() - startedAt, code, msg }
}

async function runPool(items, worker, concurrency) {
  const results = new Array(items.length)
  let cursor = 0
  const runners = Array.from({ length: concurrency }, async () => {
    while (cursor < items.length) {
      const index = cursor++
      results[index] = await worker(items[index], index)
    }
  })
  await Promise.all(runners)
  return results
}

function percentile(sorted, p) {
  if (!sorted.length) return 0
  const index = Math.min(sorted.length - 1, Math.ceil(sorted.length * p) - 1)
  return sorted[index]
}

async function main() {
  const token = await login()
  console.log('登录成功，开始压力测试...\n')

  // 1. 并发防超卖：20 个请求抢同一座位同一时段
  const sameSeat = { seatId: 22, bizDate: futureDate(7), slotStart: 28, slotEnd: 30 }
  const oversellResults = await runPool(
    Array.from({ length: 20 }, () => sameSeat),
    item => createReservation(token, item),
    20
  )
  const oversellSuccess = oversellResults.filter(r => r.code === 1).length
  console.log('=== 并发防超卖 ===')
  console.log(`20 个并发请求抢同一座位时段：成功 ${oversellSuccess} 单，失败 ${20 - oversellSuccess} 单`)
  console.log(oversellSuccess === 1 ? '结论：通过，无超卖\n' : '结论：异常，出现超卖\n')

  // 2. 吞吐压测：TOTAL 个唯一座位/日期/时段组合
  const items = Array.from({ length: TOTAL }, (_, i) => {
    const seatId = (i % 22) + 1
    const day = (Math.floor(i / 22) % 7) + 1
    const windowIndex = Math.floor(i / (22 * 7)) % 3
    const start = [16, 18, 20][windowIndex]
    return { seatId, bizDate: futureDate(day), slotStart: start, slotEnd: start + 2 }
  })

  const startedAt = Date.now()
  const results = await runPool(items, item => createReservation(token, item), CONCURRENCY)
  const elapsed = Date.now() - startedAt

  const success = results.filter(r => r.code === 1).length
  const failed = results.length - success
  const latencies = results.map(r => r.ms).sort((a, b) => a - b)
  const avg = latencies.reduce((sum, value) => sum + value, 0) / latencies.length
  const qps = (results.length / (elapsed / 1000)).toFixed(1)

  console.log('=== 吞吐压测 ===')
  console.log(`总请求 ${results.length}，并发 ${CONCURRENCY}，耗时 ${elapsed} ms`)
  console.log(`成功 ${success}，失败 ${failed}`)
  console.log(`QPS ${qps}`)
  console.log(
    `延迟 avg ${avg.toFixed(1)} ms / P50 ${percentile(latencies, 0.5).toFixed(1)} ms / ` +
      `P95 ${percentile(latencies, 0.95).toFixed(1)} ms / max ${latencies[latencies.length - 1].toFixed(1)} ms`
  )

  const failures = [...new Set(results.filter(r => r.code !== 1).map(r => r.msg))].slice(0, 3)
  if (failures.length) {
    console.log(`失败原因示例：${failures.join(' | ')}`)
  }
}

main().catch(error => {
  console.error(error)
  process.exit(1)
})

<template>
  <div ref="chartEl" class="trend-chart"></div>
</template>

<script setup>
import { onBeforeUnmount, onMounted, ref, watch } from 'vue'
import * as echarts from 'echarts'

const props = defineProps({
  dateList: { type: Array, default: () => [] },
  turnoverList: { type: Array, default: () => [] },
  orderCountList: { type: Array, default: () => [] }
})

const chartEl = ref()
let chart = null

const render = () => {
  if (!chart) return
  chart.setOption({
    tooltip: { trigger: 'axis' },
    legend: {
      data: ['营业额', '预约量'],
      right: 10,
      top: 0,
      textStyle: { color: '#5a716d' }
    },
    grid: { left: 56, right: 56, top: 42, bottom: 34 },
    xAxis: {
      type: 'category',
      boundaryGap: true,
      data: props.dateList.map(date => date.slice(5)),
      axisLine: { lineStyle: { color: '#d7e3e0' } },
      axisTick: { show: false },
      axisLabel: { color: '#6b807c' }
    },
    yAxis: [
      {
        type: 'value',
        name: '营业额(元)',
        nameTextStyle: { color: '#8a9b98' },
        axisLabel: { color: '#6b807c' },
        splitLine: { lineStyle: { color: '#eef4f2' } }
      },
      {
        type: 'value',
        name: '预约量',
        nameTextStyle: { color: '#8a9b98' },
        axisLabel: { color: '#6b807c' },
        splitLine: { show: false }
      }
    ],
    series: [
      {
        name: '营业额',
        type: 'bar',
        barWidth: 16,
        itemStyle: { color: '#2f9e8f', borderRadius: [6, 6, 0, 0] },
        data: props.turnoverList
      },
      {
        name: '预约量',
        type: 'line',
        smooth: true,
        yAxisIndex: 1,
        symbolSize: 7,
        lineStyle: { width: 3, color: '#f6a35c' },
        itemStyle: { color: '#f6a35c' },
        areaStyle: { color: 'rgba(246, 163, 92, 0.12)' },
        data: props.orderCountList
      }
    ]
  })
}

const resize = () => {
  if (chart) chart.resize()
}

onMounted(() => {
  chart = echarts.init(chartEl.value)
  render()
  window.addEventListener('resize', resize)
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', resize)
  if (chart) {
    chart.dispose()
    chart = null
  }
})

watch(
  () => [props.dateList, props.turnoverList, props.orderCountList],
  render,
  { deep: true }
)
</script>

<style scoped>
.trend-chart {
  width: 100%;
  height: 330px;
}
</style>

<template>
  <div class="app">
    <h1>📦 Kafka 订单实时监控</h1>

    <!-- 创建订单表单 -->
    <div class="create-order">
      <input
        v-model="productName"
        placeholder="商品名称"
        type="text"
      />
      <input
        v-model.number="quantity"
        placeholder="数量"
        type="number"
        min="1"
      />
      <input
        v-model.number="price"
        placeholder="价格"
        type="number"
        min="0.01"
        step="0.01"
      />
      <button @click="submitOrder" :disabled="submitting">
        {{ submitting ? '提交中...' : '提交订单' }}
      </button>
    </div>

    <!-- 订单状态列表 -->
    <div class="order-list" ref="orderList">
      <div
        v-for="(order, index) in orders"
        :key="index"
        class="order-item"
        :class="order.status"
      >
        <span class="order-id">{{ formatOrderId(order.orderId) }}</span>
        <span class="product">{{ order.productName }}</span>
        <span class="status" :class="order.status">{{ order.status }}</span>
        <span class="message">{{ order.message }}</span>
        <span class="time">{{ formatTime(order.updateTime) }}</span>
      </div>
    </div>
  </div>
</template>

<script>
import { ref, onMounted, onBeforeUnmount, nextTick } from 'vue'

export default {
  setup() {
    // 表单数据
    const productName = ref('')
    const quantity = ref(1)
    const price = ref(99.99)
    const submitting = ref(false)

    // 订单列表
    const orders = ref([])
    const orderList = ref(null)

    // WebSocket 相关
    let ws = null
    let reconnectTimeout = null

    // 辅助函数：格式化订单号（显示前8位）
    const formatOrderId = (id) => {
      if (!id) return ''
      return id.length > 8 ? id.substring(0, 8) + '…' : id
    }

    // 辅助函数：格式化时间（HH:MM:SS）
    const formatTime = (timestamp) => {
      const date = new Date(timestamp)
      return `${date.getHours().toString().padStart(2, '0')}:${date
        .getMinutes()
        .toString()
        .padStart(2, '0')}:${date.getSeconds().toString().padStart(2, '0')}`
    }

    // 连接 WebSocket
    const connectWebSocket = () => {
      // 请根据实际后端 WebSocket 地址修改
      ws = new WebSocket('ws://localhost:1000/ws')

      ws.onopen = () => {
        console.log('WebSocket 连接成功')
        // 如果需要认证或订阅，可在此发送消息，例如：
        // ws.send(JSON.stringify({ type: 'subscribe', topic: 'order-status' }))
      }

      ws.onmessage = (event) => {
        try {
          const data = JSON.parse(event.data)
          // 只处理订单状态消息，其他类型可忽略或按需处理
          if (data.type === 'orderStatus') {
            orders.value.unshift(data) // 最新消息显示在最前面
            // 保留最近 20 条记录，避免列表过长
            if (orders.value.length > 20) {
              orders.value.pop()
            }
            // 自动滚动到底部
            nextTick(() => {
              if (orderList.value) {
                orderList.value.scrollTop = orderList.value.scrollHeight
              }
            })
          } else if (data.type === 'error') {
            alert('系统错误：' + data.message)
          }
        } catch (e) {
          console.error('解析消息失败', e)
        }
      }

      ws.onerror = (error) => {
        console.error('WebSocket 错误', error)
      }

      ws.onclose = () => {
        console.log('WebSocket 连接关闭，尝试重连...')
        handleReconnect()
      }
    }

    // 重连逻辑
    const handleReconnect = () => {
      if (reconnectTimeout) return
      reconnectTimeout = setTimeout(() => {
        console.log('正在重连...')
        connectWebSocket()
        reconnectTimeout = null
      }, 3000)
    }

    // 提交订单（使用 HTTP POST）
    const submitOrder = async () => {
      if (!productName.value || quantity.value < 1 || price.value <= 0) {
        alert('请完整填写订单信息')
        return
      }

      submitting.value = true
      try {
        const response = await fetch('http://localhost:1000/api/orders', {
          method: 'POST',
          headers: { 'Content-Type': 'application/json' },
          body: JSON.stringify({
            productName: productName.value,
            quantity: quantity.value,
            price: price.value,
          }),
        })
        if (!response.ok) throw new Error('创建订单失败')
        const order = await response.json()
        console.log('订单创建成功', order)
        // 清空表单
        productName.value = ''
        quantity.value = 1
        price.value = 99.99
      } catch (error) {
        console.error(error)
        alert('创建订单失败，请稍后重试')
      } finally {
        submitting.value = false
      }
    }

    onMounted(() => {
      connectWebSocket()
    })

    onBeforeUnmount(() => {
      if (ws) {
        ws.close()
      }
      if (reconnectTimeout) {
        clearTimeout(reconnectTimeout)
      }
    })

    return {
      productName,
      quantity,
      price,
      submitting,
      orders,
      orderList,
      formatOrderId,
      formatTime,
      submitOrder,
    }
  },
}
</script>

<style scoped>
.app {
  max-width: 900px;
  margin: 0 auto;
  padding: 20px;
  font-family: 'Segoe UI', Roboto, Arial, sans-serif;
  background: #f5f7fa;
  min-height: 100vh;
}

h1 {
  color: #2c3e50;
  font-weight: 400;
  margin-bottom: 20px;
  border-bottom: 2px solid #42b983;
  padding-bottom: 10px;
}

/* 表单区域 */
.create-order {
  display: flex;
  gap: 12px;
  margin-bottom: 24px;
  flex-wrap: wrap;
  background: white;
  padding: 20px;
  border-radius: 8px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.05);
}

.create-order input {
  padding: 10px 12px;
  border: 1px solid #dcdfe6;
  border-radius: 6px;
  flex: 1 1 160px;
  font-size: 14px;
  transition: border 0.2s;
}

.create-order input:focus {
  outline: none;
  border-color: #42b983;
}

.create-order button {
  padding: 10px 24px;
  background-color: #42b983;
  color: white;
  border: none;
  border-radius: 6px;
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  transition: background-color 0.2s;
}

.create-order button:hover:not(:disabled) {
  background-color: #3aa876;
}

.create-order button:disabled {
  background-color: #a8d5ba;
  cursor: not-allowed;
}

/* 订单列表容器 */
.order-list {
  height: 550px;
  overflow-y: auto;
  border: 1px solid #e4e7ed;
  border-radius: 8px;
  background: white;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.05);
  padding: 8px;
}

/* 单个订单项 */
.order-item {
  padding: 12px 16px;
  margin-bottom: 8px;
  border-radius: 6px;
  background: #f9f9fc;
  border-left: 4px solid transparent;
  display: flex;
  gap: 16px;
  align-items: center;
  font-size: 14px;
  transition: background 0.2s;
}

.order-item:hover {
  background: #f0f2f5;
}

/* 状态对应的左边框颜色 */
.order-item.SUCCESS {
  border-left-color: #42b983;
}
.order-item.FAILED {
  border-left-color: #f56c6c;
}
.order-item.PENDING {
  border-left-color: #e6a23c;
}
.order-item.ERROR {
  border-left-color: #909399;
}

.order-id {
  font-family: 'Courier New', monospace;
  color: #606266;
  min-width: 90px;
  font-size: 13px;
}

.product {
  font-weight: 600;
  color: #2c3e50;
  min-width: 120px;
}

.status {
  padding: 4px 10px;
  border-radius: 30px;
  color: white;
  font-size: 12px;
  font-weight: 500;
  min-width: 70px;
  text-align: center;
  text-transform: uppercase;
  letter-spacing: 0.5px;
}

.status.SUCCESS {
  background-color: #42b983;
}
.status.FAILED {
  background-color: #f56c6c;
}
.status.PENDING {
  background-color: #e6a23c;
}
.status.ERROR {
  background-color: #909399;
}

.message {
  flex: 1;
  color: #606266;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.time {
  color: #aaa;
  font-size: 12px;
  min-width: 80px;
  text-align: right;
}
</style>
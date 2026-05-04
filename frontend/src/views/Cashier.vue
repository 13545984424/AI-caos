<template>
  <div class="cashier">
    <el-card shadow="hover">
      <template #header>
        <div class="card-header">
          <span>前台收银</span>
          <div class="header-right">
            <el-button type="info" @click="clearAll">
              <el-icon><Delete /></el-icon>清空
            </el-button>
            <el-button type="warning" @click="voidOrder">
              <el-icon><Close /></el-icon>作废
            </el-button>
          </div>
        </div>
      </template>
      <div class="cashier-container">
        <div class="left-section">
          <el-form :inline="true" class="scan-form">
            <el-form-item label="商品条码">
              <el-input
                v-model="scanCode"
                placeholder="请输入商品条码或名称"
                @keyup.enter="addGoodsByBarcode"
                autofocus
                style="width: 300px"
              />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="addGoodsByBarcode">
                <el-icon><Search /></el-icon>添加
              </el-button>
              <el-button type="success" @click="showGoodsDialog = true">
                <el-icon><Goods /></el-icon>选择商品
              </el-button>
            </el-form-item>
          </el-form>
          <el-table :data="orderItems" style="width: 100%" class="order-table" border>
            <el-table-column prop="goodsId" label="商品ID" width="80"></el-table-column>
            <el-table-column prop="goodsName" label="商品名称"></el-table-column>
            <el-table-column prop="unitPrice" label="单价" width="100">
              <template #default="scope">
                ¥{{ scope.row.unitPrice.toFixed(2) }}
              </template>
            </el-table-column>
            <el-table-column prop="quantity" label="数量" width="140">
              <template #default="scope">
                <el-input-number
                  v-model="scope.row.quantity"
                  :min="1"
                  :max="999"
                  size="small"
                  @change="updateSubtotal(scope.row)"
                />
              </template>
            </el-table-column>
            <el-table-column prop="subtotal" label="小计" width="120">
              <template #default="scope">
                ¥{{ scope.row.subtotal.toFixed(2) }}
              </template>
            </el-table-column>
            <el-table-column label="操作" width="80">
              <template #default="scope">
                <el-button type="danger" size="small" @click="removeItem(scope.$index)">
                  <el-icon><Delete /></el-icon>
                </el-button>
              </template>
            </el-table-column>
          </el-table>
        </div>
        <div class="right-section">
          <el-card class="settlement-card">
            <template #header>
              <span>结算信息</span>
            </template>
            <div class="settlement-info">
              <div class="info-item">
                <span>商品数量：</span>
                <span>{{ totalQuantity }}</span>
              </div>
              <div class="info-item">
                <span>商品总价：</span>
                <span>¥{{ totalAmount.toFixed(2) }}</span>
              </div>
              <div class="info-item">
                <span>优惠金额：</span>
                <span>¥{{ discountAmount.toFixed(2) }}</span>
              </div>
              <div class="info-item total">
                <span>应付金额：</span>
                <span>¥{{ payableAmount.toFixed(2) }}</span>
              </div>
            </div>

            <div class="member-section">
              <el-form :inline="true" class="member-form">
                <el-form-item label="会员卡号">
                  <el-input v-model="memberCard" placeholder="请输入会员卡号" @keyup.enter="searchMember" style="width: 150px" />
                </el-form-item>
                <el-form-item>
                  <el-button type="primary" @click="searchMember">
                    <el-icon><Search /></el-icon>查询
                  </el-button>
                  <el-button @click="clearMember">清除</el-button>
                </el-form-item>
              </el-form>
              <div v-if="memberInfo" class="member-info">
                <div class="info-item">
                  <span>会员姓名：</span>
                  <span>{{ memberInfo.memberName }}</span>
                </div>
                <div class="info-item">
                  <span>当前积分：</span>
                  <span>{{ memberInfo.points }}</span>
                </div>
                <div class="info-item">
                  <span>本次获得积分：</span>
                  <span>{{ pointsEarned }}</span>
                </div>
                <el-form-item label="使用积分">
                  <el-input-number v-model="pointsUsed" :min="0" :max="memberInfo.points" @change="calculatePayable" />
                </el-form-item>
              </div>
            </div>

            <div class="payment-section">
              <el-radio-group v-model="paymentMethod" @change="calculateChange">
                <el-radio label="1">现金</el-radio>
                <el-radio label="2">银行卡</el-radio>
                <el-radio label="3">移动支付</el-radio>
              </el-radio-group>
              <div v-if="paymentMethod === '1'" class="cash-payment">
                <el-form-item label="实付金额">
                  <el-input v-model.number="cashReceived" type="number" @change="calculateChange" style="width: 120px" />
                </el-form-item>
                <div class="info-item">
                  <span>找零金额：</span>
                  <span>¥{{ changeAmount.toFixed(2) }}</span>
                </div>
              </div>
            </div>

            <div class="action-buttons">
              <el-button type="primary" size="large" @click="submitOrder" :disabled="orderItems.length === 0">
                <el-icon><Check /></el-icon>结算
              </el-button>
              <el-button type="success" size="large" @click="printReceipt" :disabled="!orderCompleted">
                <el-icon><Printer /></el-icon>打印
              </el-button>
            </div>
          </el-card>
        </div>
      </div>
    </el-card>

    <el-dialog v-model="showGoodsDialog" title="选择商品" width="900px" destroy-on-close>
      <div class="goods-search">
        <el-input
          v-model="goodsSearchKeyword"
          placeholder="输入条码或名称搜索商品"
          @input="searchGoods"
          @keyup.enter="searchGoods"
          style="width: 400px; margin-bottom: 20px"
        >
          <template #append>
            <el-button type="primary" @click="searchGoods">
              <el-icon><Search /></el-icon>搜索
            </el-button>
          </template>
        </el-input>
        <el-button type="success" @click="loadAllGoods" style="margin-left: 10px">
          <el-icon><Goods /></el-icon>加载全部商品
        </el-button>
      </div>
      <el-table
        :data="searchResults"
        style="width: 100%"
        height="400"
        @row-click="selectGoods"
        highlight-current-row
        border
      >
        <el-table-column prop="goodsId" label="商品ID" width="80"></el-table-column>
        <el-table-column label="图片" width="80">
          <template #default="scope">
            <el-image
              v-if="scope.row.imageUrl"
              :src="scope.row.imageUrl"
              fit="cover"
              style="width: 50px; height: 50px"
            />
            <span v-else style="color: #999">无图</span>
          </template>
        </el-table-column>
        <el-table-column prop="goodsName" label="商品名称"></el-table-column>
        <el-table-column prop="barcode" label="条码" width="150"></el-table-column>
        <el-table-column prop="price" label="售价" width="100">
          <template #default="scope">
            ¥{{ scope.row.price }}
          </template>
        </el-table-column>
        <el-table-column prop="stock" label="库存" width="100"></el-table-column>
      </el-table>
    </el-dialog>

    <el-dialog
      v-model="orderCompleteDialogVisible"
      title="订单完成"
      width="500px"
    >
      <div class="order-complete-info">
        <div class="info-item">
          <span>订单编号：</span>
          <span>{{ orderNo }}</span>
        </div>
        <div class="info-item">
          <span>交易时间：</span>
          <span>{{ orderTime }}</span>
        </div>
        <div class="info-item">
          <span>支付方式：</span>
          <span>{{ getPaymentMethodText(paymentMethod) }}</span>
        </div>
        <div class="info-item">
          <span>交易金额：</span>
          <span>¥{{ payableAmount.toFixed(2) }}</span>
        </div>
        <div v-if="paymentMethod === '1'" class="info-item">
          <span>找零金额：</span>
          <span>¥{{ changeAmount.toFixed(2) }}</span>
        </div>
        <div v-if="memberInfo" class="info-item">
          <span>会员积分：</span>
          <span>获得 {{ pointsEarned }} 积分</span>
        </div>
      </div>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="orderCompleteDialogVisible = false; resetOrder">继续收银</el-button>
          <el-button type="primary" @click="printReceipt; orderCompleteDialogVisible = false; resetOrder">打印并继续</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import { ref, reactive, computed } from 'vue'
import { Delete, Close, Search, Check, Printer, Goods } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { goodsAPI, memberAPI, saleAPI } from '../utils/api'

export default {
  name: 'Cashier',
  components: {
    Delete,
    Close,
    Search,
    Check,
    Printer,
    Goods
  },
  setup() {
    const scanCode = ref('')
    const memberCard = ref('')
    const paymentMethod = ref('1')
    const cashReceived = ref(0)
    const pointsUsed = ref(0)
    const orderCompleteDialogVisible = ref(false)
    const orderCompleted = ref(false)
    const orderNo = ref('')
    const orderTime = ref('')
    const showGoodsDialog = ref(false)
    const goodsSearchKeyword = ref('')
    const searchResults = ref([])

    const orderItems = ref([])
    const memberInfo = ref(null)

    const totalQuantity = computed(() => {
      return orderItems.value.reduce((total, item) => total + item.quantity, 0)
    })

    const totalAmount = computed(() => {
      return orderItems.value.reduce((total, item) => total + item.subtotal, 0)
    })

    const discountAmount = computed(() => {
      return 0
    })

    const pointsEarned = computed(() => {
      return Math.floor(totalAmount.value / 10)
    })

    const payableAmount = computed(() => {
      const pointsDiscount = pointsUsed.value / 100
      return Math.max(0, totalAmount.value - discountAmount.value - pointsDiscount)
    })

    const changeAmount = computed(() => {
      if (paymentMethod.value === '1') {
        return Math.max(0, cashReceived.value - payableAmount.value)
      }
      return 0
    })

    const updateSubtotal = (row) => {
      row.subtotal = row.unitPrice * row.quantity
    }

    const addGoodsByBarcode = async () => {
      if (!scanCode.value) return

      try {
        const res = await goodsAPI.getByBarcode(scanCode.value)
        if (res.data) {
          addGoodsToOrder(res.data)
          scanCode.value = ''
        } else {
          ElMessage.warning('商品不存在')
        }
      } catch (error) {
        ElMessage.warning('商品不存在或查询失败')
      }
    }

    const addGoodsToOrder = (goods) => {
      const existingItem = orderItems.value.find(item => item.goodsId === goods.goodsId)
      if (existingItem) {
        existingItem.quantity++
        existingItem.subtotal = existingItem.unitPrice * existingItem.quantity
      } else {
        orderItems.value.push({
          goodsId: goods.goodsId,
          goodsName: goods.goodsName,
          barcode: goods.barcode,
          unitPrice: Number(goods.price),
          quantity: 1,
          subtotal: Number(goods.price)
        })
      }
    }

    const increaseQuantity = (index) => {
      orderItems.value[index].quantity++
      orderItems.value[index].subtotal = orderItems.value[index].unitPrice * orderItems.value[index].quantity
    }

    const decreaseQuantity = (index) => {
      if (orderItems.value[index].quantity > 1) {
        orderItems.value[index].quantity--
        orderItems.value[index].subtotal = orderItems.value[index].unitPrice * orderItems.value[index].quantity
      } else {
        removeItem(index)
      }
    }

    const removeItem = (index) => {
      orderItems.value.splice(index, 1)
    }

    const clearAll = () => {
      orderItems.value = []
      clearMember()
      resetPayment()
    }

    const voidOrder = () => {
      ElMessageBox.confirm('确定要作废当前订单吗？', '警告', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        clearAll()
        ElMessage.success('订单已作废')
      }).catch(() => {
      })
    }

    const searchGoods = async () => {
      if (!goodsSearchKeyword.value) {
        searchResults.value = []
        return
      }
      try {
        const res = await goodsAPI.search(goodsSearchKeyword.value)
        searchResults.value = res.data || []
      } catch (error) {
        console.error('搜索商品失败:', error)
        ElMessage.error('搜索商品失败')
      }
    }

    const loadAllGoods = async () => {
      try {
        const res = await goodsAPI.getCashierList()
        searchResults.value = res.data || []
      } catch (error) {
        console.error('加载商品失败:', error)
        ElMessage.error('加载商品失败')
      }
    }

    const selectGoods = (row) => {
      addGoodsToOrder(row)
      showGoodsDialog.value = false
      goodsSearchKeyword.value = ''
      searchResults.value = []
    }

    const searchMember = async () => {
      if (!memberCard.value) return

      try {
        const res = await memberAPI.getByCard(memberCard.value)
        if (res.data) {
          memberInfo.value = res.data
          ElMessage.success('会员查询成功')
        } else {
          ElMessage.warning('会员不存在')
        }
      } catch (error) {
        ElMessage.error('会员查询失败')
      }
    }

    const clearMember = () => {
      memberCard.value = ''
      memberInfo.value = null
      pointsUsed.value = 0
    }

    const resetPayment = () => {
      paymentMethod.value = '1'
      cashReceived.value = 0
      pointsUsed.value = 0
    }

    const calculateChange = () => {
      if (paymentMethod.value !== '1') {
        cashReceived.value = 0
      }
    }

    const calculatePayable = () => {
    }

    const submitOrder = async () => {
      if (orderItems.value.length === 0) return

      if (paymentMethod.value === '1' && cashReceived.value < payableAmount.value) {
        ElMessage.warning('实付金额不足')
        return
      }

      if (memberInfo.value && pointsUsed.value > memberInfo.value.points) {
        ElMessage.warning('积分不足')
        return
      }

      try {
        const orderData = {
          order: {
            memberId: memberInfo.value ? memberInfo.value.memberId : null,
            paymentMethod: parseInt(paymentMethod.value),
            pointsUsed: pointsUsed.value,
            pointsEarned: pointsEarned.value
          },
          items: orderItems.value.map(item => ({
            goodsId: item.goodsId,
            goodsName: item.goodsName,
            barcode: item.barcode,
            quantity: item.quantity,
            unitPrice: item.unitPrice,
            subtotal: item.subtotal
          }))
        }

        const res = await saleAPI.create(orderData)
        orderNo.value = res.data.orderNo || 'SO' + new Date().getTime()
        orderTime.value = new Date().toLocaleString()
        orderCompleted.value = true
        orderCompleteDialogVisible.value = true

        ElMessage.success('订单提交成功')
      } catch (error) {
        console.error('订单提交失败:', error)
        ElMessage.error('订单提交失败')
      }
    }

    const printReceipt = () => {
      if (!orderCompleted.value) return
      ElMessage.success('收据打印成功')
    }

    const resetOrder = () => {
      orderItems.value = []
      clearMember()
      resetPayment()
      orderCompleted.value = false
      orderNo.value = ''
      orderTime.value = ''
    }

    const getPaymentMethodText = (method) => {
      switch (method) {
        case '1': return '现金'
        case '2': return '银行卡'
        case '3': return '移动支付'
        default: return '未知'
      }
    }

    return {
      scanCode,
      memberCard,
      paymentMethod,
      cashReceived,
      pointsUsed,
      orderCompleteDialogVisible,
      orderCompleted,
      orderNo,
      orderTime,
      orderItems,
      memberInfo,
      totalQuantity,
      totalAmount,
      discountAmount,
      pointsEarned,
      payableAmount,
      changeAmount,
      showGoodsDialog,
      goodsSearchKeyword,
      searchResults,
      updateSubtotal,
      addGoodsByBarcode,
      increaseQuantity,
      decreaseQuantity,
      removeItem,
      clearAll,
      voidOrder,
      searchGoods,
      loadAllGoods,
      selectGoods,
      searchMember,
      clearMember,
      calculateChange,
      calculatePayable,
      submitOrder,
      printReceipt,
      resetOrder,
      getPaymentMethodText
    }
  }
}
</script>

<style scoped>
.cashier {
  padding: 0;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.header-right {
  display: flex;
  gap: 10px;
}

.cashier-container {
  display: flex;
  gap: 20px;
  margin-top: 20px;
  overflow: hidden;
}

.left-section {
  flex: 1;
  min-width: 0;
  overflow: hidden;
}

.right-section {
  width: 400px;
  flex-shrink: 0;
  overflow: hidden;
}

.scan-form {
  margin-bottom: 20px;
}

.order-table {
  border: 1px solid #ebeef5;
  border-radius: 4px;
}

.settlement-info {
  margin-bottom: 20px;
}

.info-item {
  display: flex;
  justify-content: space-between;
  margin-bottom: 10px;
  padding: 5px 0;
  border-bottom: 1px solid #f0f0f0;
}

.info-item.total {
  font-size: 18px;
  font-weight: bold;
  color: #003366;
  border-bottom: none;
  margin-top: 10px;
  padding-top: 10px;
  border-top: 2px solid #003366;
}

.member-section {
  margin-bottom: 20px;
  padding: 15px;
  background-color: #f5f7fa;
  border-radius: 4px;
}

.member-form {
  margin-bottom: 15px;
}

.member-info {
  margin-top: 10px;
}

.payment-section {
  margin-bottom: 20px;
}

.cash-payment {
  margin-top: 15px;
  padding: 15px;
  background-color: #f5f7fa;
  border-radius: 4px;
}

.action-buttons {
  display: flex;
  gap: 10px;
  margin-top: 20px;
}

.action-buttons .el-button {
  flex: 1;
}

.order-complete-info {
  padding: 20px 0;
}

.dialog-footer {
  width: 100%;
  display: flex;
  justify-content: flex-end;
}

.goods-search {
  display: flex;
  justify-content: center;
}

@media (max-width: 1024px) {
  .cashier-container {
    flex-direction: column;
  }

  .right-section {
    width: 100%;
  }
}
</style>
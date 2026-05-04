<template>
  <div class="goods-management">
    <el-card shadow="hover">
      <template #header>
        <div class="card-header">
          <span>商品信息管理</span>
          <el-button type="primary" @click="dialogVisible = true">
            <el-icon><Plus /></el-icon>添加商品
          </el-button>
        </div>
      </template>
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="商品名称">
          <el-input v-model="searchForm.goodsName" placeholder="请输入商品名称"></el-input>
        </el-form-item>
        <el-form-item label="商品分类">
          <el-select v-model="searchForm.categoryId" placeholder="请选择商品分类">
            <el-option label="全部" value="0"></el-option>
            <el-option
              v-for="item in categories"
              :key="item.categoryId"
              :label="item.categoryName"
              :value="item.categoryId"
            ></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="商品状态">
          <el-select v-model="searchForm.status" placeholder="请选择商品状态">
            <el-option label="全部" value="-1"></el-option>
            <el-option label="正常" value="1"></el-option>
            <el-option label="下架" value="0"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="search">
            <el-icon><Search /></el-icon>查询
          </el-button>
          <el-button @click="reset">重置</el-button>
        </el-form-item>
      </el-form>
      <el-table :data="paginatedData" style="width: 100%">
        <el-table-column prop="goodsId" label="商品ID" width="80"></el-table-column>
        <el-table-column label="商品图片" width="100">
          <template #default="scope">
            <el-image
              :src="scope.row.imageUrl"
              fit="cover"
              style="width: 60px; height: 60px; border-radius: 4px"
            ></el-image>
          </template>
        </el-table-column>
        <el-table-column prop="goodsName" label="商品名称"></el-table-column>
        <el-table-column prop="categoryName" label="商品分类" width="120"></el-table-column>
        <el-table-column prop="barcode" label="商品条码" width="150"></el-table-column>
        <el-table-column prop="price" label="商品价格" width="100">
          <template #default="scope">
            ¥{{ scope.row.price.toFixed(2) }}
          </template>
        </el-table-column>
        <el-table-column prop="stock" label="库存数量" width="100"></el-table-column>
        <el-table-column prop="status" label="商品状态" width="100">
          <template #default="scope">
            <el-tag :type="scope.row.status === 1 ? 'success' : 'danger'">
              {{ scope.row.status === 1 ? '正常' : '下架' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180"></el-table-column>
        <el-table-column label="操作" width="280">
          <template #default="scope">
            <div class="action-buttons">
              <el-button type="primary" size="small" @click="editGoods(scope.row)">
                <el-icon><Edit /></el-icon>编辑
              </el-button>
              <el-button type="success" size="small" @click="updateStatus(scope.row)">
                <el-icon><Switch /></el-icon>{{ scope.row.status === 1 ? '下架' : '上架' }}
              </el-button>
              <el-button type="danger" size="small" @click="deleteGoods(scope.row.goodsId)">
                <el-icon><Delete /></el-icon>删除
              </el-button>
            </div>
          </template>
        </el-table-column>
      </el-table>
      <div class="pagination-container">
        <el-pagination
          v-model:current-page="currentPage"
          v-model:page-size="pageSize"
          :page-sizes="[10, 20, 50, 100]"
          layout="total, sizes, prev, pager, next, jumper"
          :total="filteredData.length"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        ></el-pagination>
      </div>
    </el-card>

    <!-- 添加/编辑商品对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="600px"
    >
      <el-form :model="form" :rules="rules" ref="formRef">
        <el-form-item label="商品名称" prop="goodsName">
          <el-input v-model="form.goodsName" placeholder="请输入商品名称"></el-input>
        </el-form-item>
        <el-form-item label="商品分类" prop="categoryId">
          <el-select v-model="form.categoryId" placeholder="请选择商品分类">
            <el-option
              v-for="item in categories"
              :key="item.categoryId"
              :label="item.categoryName"
              :value="item.categoryId"
            ></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="商品条码" prop="barcode">
          <el-input v-model="form.barcode" placeholder="请输入商品条码"></el-input>
        </el-form-item>
        <el-form-item label="商品价格" prop="price">
          <el-input v-model.number="form.price" placeholder="请输入商品价格" type="number"></el-input>
        </el-form-item>
        <el-form-item label="成本价格" prop="costPrice">
          <el-input v-model.number="form.costPrice" placeholder="请输入成本价格" type="number"></el-input>
        </el-form-item>
        <el-form-item label="库存数量" prop="stock">
          <el-input v-model.number="form.stock" placeholder="请输入库存数量" type="number"></el-input>
        </el-form-item>
        <el-form-item label="最小库存阈值" prop="minStock">
          <el-input v-model.number="form.minStock" placeholder="请输入最小库存阈值" type="number"></el-input>
        </el-form-item>
        <el-form-item label="商品状态" prop="status">
          <el-select v-model="form.status" placeholder="请选择商品状态">
            <el-option label="正常" value="1"></el-option>
            <el-option label="下架" value="0"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="商品图片" prop="imageUrl">
          <el-upload
            class="avatar-uploader"
            action="#"
            :show-file-list="false"
            :before-upload="beforeImageUpload"
            :http-request="handleImageUpload"
          >
            <img v-if="form.imageUrl" :src="form.imageUrl" class="avatar" />
            <el-icon v-else class="avatar-uploader-icon"><Plus /></el-icon>
          </el-upload>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="submitForm">确定</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import { ref, reactive, computed, onMounted } from 'vue'
import { Plus, Search, Edit, Switch, Delete } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { goodsAPI } from '../../utils/api'

export default {
  name: 'GoodsList',
  components: {
    Plus,
    Search,
    Edit,
    Switch,
    Delete
  },
  setup() {
    const dialogVisible = ref(false)
    const dialogTitle = ref('添加商品')
    const formRef = ref(null)
    const currentPage = ref(1)
    const pageSize = ref(10)

    const searchForm = reactive({
      goodsName: '',
      categoryId: '0',
      status: '-1'
    })

    const form = reactive({
      goodsId: '',
      goodsName: '',
      categoryId: '',
      barcode: '',
      price: '',
      costPrice: '',
      stock: '',
      minStock: '',
      status: '1',
      imageUrl: ''
    })

    const rules = {
      goodsName: [
        { required: true, message: '请输入商品名称', trigger: 'blur' },
        { min: 1, max: 100, message: '商品名称长度在 1 到 100 个字符', trigger: 'blur' }
      ],
      categoryId: [
        { required: true, message: '请选择商品分类', trigger: 'change' }
      ],
      barcode: [
        { required: true, message: '请输入商品条码', trigger: 'blur' }
      ],
      price: [
        { required: true, message: '请输入商品价格', trigger: 'blur' },
        { type: 'number', min: 0, message: '商品价格必须大于等于0', trigger: 'blur' }
      ],
      costPrice: [
        { required: true, message: '请输入成本价格', trigger: 'blur' },
        { type: 'number', min: 0, message: '成本价格必须大于等于0', trigger: 'blur' }
      ],
      stock: [
        { required: true, message: '请输入库存数量', trigger: 'blur' },
        { type: 'number', min: 0, message: '库存数量必须大于等于0', trigger: 'blur' }
      ],
      minStock: [
        { required: true, message: '请输入最小库存阈值', trigger: 'blur' },
        { type: 'number', min: 0, message: '最小库存阈值必须大于等于0', trigger: 'blur' }
      ]
    }

    const categories = ref([])
    const goodsList = ref([])

    const filteredData = computed(() => {
      return goodsList.value.filter(item => {
        const matchName = !searchForm.goodsName || item.goodsName.includes(searchForm.goodsName)
        const matchCategory = searchForm.categoryId === '0' || item.categoryId === parseInt(searchForm.categoryId)
        const matchStatus = searchForm.status === '-1' || item.status === parseInt(searchForm.status)
        return matchName && matchCategory && matchStatus
      })
    })

    const paginatedData = computed(() => {
      const start = (currentPage.value - 1) * pageSize.value
      const end = start + pageSize.value
      return filteredData.value.slice(start, end)
    })

    const loadCategoryList = async () => {
      try {
        const res = await goodsAPI.getCategoryList({})
        categories.value = res.data || res
      } catch (error) {
        console.error('加载分类列表失败', error)
      }
    }

    const loadGoodsList = async () => {
      try {
        const params = {
          goodsName: searchForm.goodsName,
          categoryId: searchForm.categoryId === '0' ? null : searchForm.categoryId,
          status: searchForm.status === '-1' ? null : searchForm.status
        }
        const res = await goodsAPI.getList(params)
        goodsList.value = res.data || res
      } catch (error) {
        console.error('加载商品列表失败', error)
      }
    }

    const search = () => {
      currentPage.value = 1
      loadGoodsList()
    }

    const reset = () => {
      searchForm.goodsName = ''
      searchForm.categoryId = '0'
      searchForm.status = '-1'
      currentPage.value = 1
      loadGoodsList()
    }

    const handleSizeChange = (size) => {
      pageSize.value = size
      currentPage.value = 1
    }

    const handleCurrentChange = (current) => {
      currentPage.value = current
    }

    const editGoods = (row) => {
      form.goodsId = row.goodsId
      form.goodsName = row.goodsName
      form.categoryId = row.categoryId
      form.barcode = row.barcode
      form.price = row.price
      form.costPrice = row.costPrice
      form.stock = row.stock
      form.minStock = row.minStock
      form.status = row.status.toString()
      form.imageUrl = row.imageUrl || ''
      dialogTitle.value = '编辑商品'
      dialogVisible.value = true
    }

    const updateStatus = async (row) => {
      try {
        const newStatus = row.status === 1 ? 0 : 1
        console.log('更新商品状态:', row.goodsId, newStatus)
        await goodsAPI.updateStatus(row.goodsId, newStatus)
        ElMessage.success('商品状态更新成功')
        loadGoodsList()
      } catch (error) {
        console.error('更新商品状态失败', error)
        ElMessage.error('更新商品状态失败，请重试')
      }
    }

    const deleteGoods = (goodsId) => {
      ElMessageBox.confirm('确定要删除该商品吗？', '警告', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(async () => {
        try {
          await goodsAPI.delete(goodsId)
          ElMessage.success('删除成功')
          loadGoodsList()
        } catch (error) {
        }
      }).catch(() => {
      })
    }

    const beforeImageUpload = (file) => {
      const isImage = file.type.startsWith('image/')
      const isLt5M = file.size / 1024 / 1024 < 5
      if (!isImage) {
        ElMessage.error('只能上传图片文件')
        return false
      }
      if (!isLt5M) {
        ElMessage.error('图片大小不能超过 5MB')
        return false
      }
      return true
    }

    const handleImageUpload = async (options) => {
      const { file } = options
      try {
        const formData = new FormData()
        formData.append('file', file)
        formData.append('goodsId', form.goodsId || '')
        const res = await goodsAPI.uploadImage(file, form.goodsId || '')
        if (res.code === 200) {
          form.imageUrl = res.data || res.message
          ElMessage.success('图片上传成功')
        } else {
          ElMessage.error(res.message || '图片上传失败')
        }
      } catch (error) {
        console.error('图片上传失败', error)
        ElMessage.error('图片上传失败')
      }
    }

    const submitForm = () => {
      formRef.value.validate(async (valid) => {
        if (valid) {
          try {
            const data = {
              goodsName: form.goodsName,
              categoryId: form.categoryId,
              barcode: form.barcode,
              price: parseFloat(form.price),
              costPrice: parseFloat(form.costPrice),
              stock: parseInt(form.stock),
              minStock: parseInt(form.minStock),
              status: parseInt(form.status),
              imageUrl: form.imageUrl
            }
            if (form.goodsId) {
              await goodsAPI.update({ goodsId: form.goodsId, ...data })
              ElMessage.success('编辑成功')
            } else {
              await goodsAPI.add(data)
              ElMessage.success('添加成功')
            }
            dialogVisible.value = false
            form.goodsId = ''
            form.goodsName = ''
            form.categoryId = ''
            form.barcode = ''
            form.price = ''
            form.costPrice = ''
            form.stock = ''
            form.minStock = ''
            form.status = '1'
            form.imageUrl = ''
            loadGoodsList()
          } catch (error) {
            console.error('提交表单失败', error)
          }
        }
      })
    }

    onMounted(() => {
      loadCategoryList()
      loadGoodsList()
    })

    return {
      dialogVisible,
      dialogTitle,
      formRef,
      currentPage,
      pageSize,
      searchForm,
      form,
      rules,
      categories,
      filteredData,
      paginatedData,
      search,
      reset,
      handleSizeChange,
      handleCurrentChange,
      editGoods,
      updateStatus,
      deleteGoods,
      submitForm,
      beforeImageUpload,
      handleImageUpload
    }
  }
}
</script>

<style scoped>
.goods-management {
  padding: 0;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.search-form {
  margin-bottom: 20px;
}

.pagination-container {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

.dialog-footer {
  width: 100%;
  display: flex;
  justify-content: flex-end;
}

.action-buttons {
  display: flex;
  gap: 8px;
  flex-wrap: nowrap;
}

.avatar-uploader {
  width: 100px;
  height: 100px;
  border: 1px dashed #d9d9d9;
  border-radius: 6px;
  cursor: pointer;
  position: relative;
  overflow: hidden;
  transition: border-color 0.3s;
}

.avatar-uploader:hover {
  border-color: #409eff;
}

.avatar-uploader-icon {
  font-size: 28px;
  color: #8c939d;
  width: 100px;
  height: 100px;
  line-height: 100px;
  text-align: center;
}

.avatar {
  width: 100px;
  height: 100px;
  display: block;
  object-fit: cover;
}
</style>
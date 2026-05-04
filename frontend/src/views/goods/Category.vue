<template>
  <div class="category-management">
    <el-card shadow="hover">
      <template #header>
        <div class="card-header">
          <span>商品分类管理</span>
          <el-button type="primary" @click="dialogVisible = true">
            <el-icon><Plus /></el-icon>添加分类
          </el-button>
        </div>
      </template>
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="分类名称">
          <el-input v-model="searchForm.categoryName" placeholder="请输入分类名称"></el-input>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="search">
            <el-icon><Search /></el-icon>查询
          </el-button>
          <el-button @click="reset">重置</el-button>
        </el-form-item>
      </el-form>
      <el-table :data="paginatedData" style="width: 100%">
        <el-table-column prop="categoryId" label="分类ID" width="80"></el-table-column>
        <el-table-column prop="categoryName" label="分类名称"></el-table-column>
        <el-table-column prop="parentName" label="父分类" width="150"></el-table-column>
        <el-table-column prop="level" label="分类级别" width="100">
          <template #default="scope">
            {{ scope.row.level === 1 ? '一级分类' : '二级分类' }}
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180"></el-table-column>
        <el-table-column label="操作" width="180">
          <template #default="scope">
            <div class="action-buttons">
              <el-button type="primary" size="small" @click="editCategory(scope.row)">
                <el-icon><Edit /></el-icon>编辑
              </el-button>
              <el-button type="danger" size="small" @click="deleteCategory(scope.row.categoryId)">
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

    <!-- 添加/编辑分类对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="500px"
    >
      <el-form :model="form" :rules="rules" ref="formRef">
        <el-form-item label="分类名称" prop="categoryName">
          <el-input v-model="form.categoryName" placeholder="请输入分类名称"></el-input>
        </el-form-item>
        <el-form-item label="父分类" prop="parentId">
          <el-select v-model="form.parentId" placeholder="请选择父分类">
            <el-option label="无" value="0"></el-option>
            <el-option
              v-for="item in parentCategories"
              :key="item.categoryId"
              :label="item.categoryName"
              :value="item.categoryId"
            ></el-option>
          </el-select>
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
import { Plus, Search, Edit, Delete } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { goodsAPI } from '../../utils/api'

export default {
  name: 'Category',
  components: {
    Plus,
    Search,
    Edit,
    Delete
  },
  setup() {
    const dialogVisible = ref(false)
    const dialogTitle = ref('添加分类')
    const formRef = ref(null)
    const currentPage = ref(1)
    const pageSize = ref(10)

    const searchForm = reactive({
      categoryName: ''
    })

    const form = reactive({
      categoryId: '',
      categoryName: '',
      parentId: '0'
    })

    const rules = {
      categoryName: [
        { required: true, message: '请输入分类名称', trigger: 'blur' },
        { min: 1, max: 50, message: '分类名称长度在 1 到 50 个字符', trigger: 'blur' }
      ]
    }

    const categories = ref([])
    const parentCategories = ref([])

    const filteredData = computed(() => {
      return categories.value.filter(item => {
        const matchName = !searchForm.categoryName || item.categoryName.includes(searchForm.categoryName)
        return matchName
      })
    })

    const paginatedData = computed(() => {
      const start = (currentPage.value - 1) * pageSize.value
      const end = start + pageSize.value
      return filteredData.value.slice(start, end)
    })

    const loadCategoryList = async () => {
      try {
        console.log('加载分类列表，参数:', { categoryName: searchForm.categoryName })
        const res = await goodsAPI.getCategoryList({ categoryName: searchForm.categoryName })
        categories.value = res.data || res
      } catch (error) {
        console.error('加载分类列表失败', error)
        ElMessage.error('加载分类列表失败，请重试')
      }
    }

    const loadParentCategories = async () => {
      try {
        console.log('加载父分类列表，参数:', { level: 1 })
        const res = await goodsAPI.getCategoryList({ level: 1 })
        const data = res.data || res
        parentCategories.value = data.filter(item => item.level === 1)
      } catch (error) {
        console.error('加载父分类列表失败', error)
        ElMessage.error('加载父分类列表失败，请重试')
      }
    }

    const search = () => {
      currentPage.value = 1
      loadCategoryList()
    }

    const reset = () => {
      searchForm.categoryName = ''
      currentPage.value = 1
      loadCategoryList()
    }

    const handleSizeChange = (size) => {
      pageSize.value = size
      currentPage.value = 1
    }

    const handleCurrentChange = (current) => {
      currentPage.value = current
    }

    const editCategory = (row) => {
      form.categoryId = row.categoryId
      form.categoryName = row.categoryName
      form.parentId = row.parentId ? row.parentId.toString() : '0'
      dialogTitle.value = '编辑分类'
      dialogVisible.value = true
    }

    const deleteCategory = (categoryId) => {
      ElMessageBox.confirm('确定要删除该分类吗？', '警告', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(async () => {
        try {
          console.log('删除分类:', categoryId)
          await goodsAPI.deleteCategory(categoryId)
          ElMessage.success('删除成功')
          loadCategoryList()
          loadParentCategories()
        } catch (error) {
          console.error('删除分类失败', error)
          ElMessage.error('删除分类失败，请重试')
        }
      }).catch(() => {
      })
    }

    const submitForm = () => {
      formRef.value.validate(async (valid) => {
        if (valid) {
          try {
            const data = {
              categoryName: form.categoryName,
              parentId: parseInt(form.parentId) || 0
            }
            console.log('提交分类表单:', form.categoryId ? '编辑' : '添加', data)
            if (form.categoryId) {
              await goodsAPI.updateCategory({ categoryId: form.categoryId, ...data })
              ElMessage.success('编辑成功')
            } else {
              await goodsAPI.addCategory(data)
              ElMessage.success('添加成功')
            }
            dialogVisible.value = false
            form.categoryId = ''
            form.categoryName = ''
            form.parentId = '0'
            loadCategoryList()
            loadParentCategories()
          } catch (error) {
            console.error('提交表单失败', error)
            ElMessage.error('提交表单失败，请重试')
          }
        }
      })
    }

    onMounted(() => {
      loadCategoryList()
      loadParentCategories()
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
      filteredData,
      paginatedData,
      parentCategories,
      search,
      reset,
      handleSizeChange,
      handleCurrentChange,
      editCategory,
      deleteCategory,
      submitForm
    }
  }
}
</script>

<style scoped>
.category-management {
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
</style>
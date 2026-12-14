<script setup>
import { reactive, ref, inject, watch, nextTick } from 'vue'
import { ElMessage } from 'element-plus'

// 标题图片裁剪组件：选择图片 -> 在裁剪框中调整 -> 裁剪并上传 -> 把图片地址回传给父组件
const props = defineProps({
  avatar: Boolean,
  modelValue: { type: Boolean, default: false }
})
const emit = defineEmits(['update:modelValue', 'cropped'])

const axios = inject('axios')
const cropper = ref(null)
const uploading = ref(false)
const option = reactive({
  img: '', // 被裁剪的图片，base64 或图片地址
  autoCropWidth: props.avatar ? 238 : 425,
  autoCropHeight: 238,
  fixedBox: true, // 固定裁剪框大小，不允许改变
  fixed: true, // 裁剪框固定宽高比
  fixedNumber: props.avatar ? [1,1] : [16, 9],
  centerBox: true,
  outputType: 'jpeg'
})

watch(
  () => props.modelValue,
  (visible) => {
    if (!visible) {
      // 关闭对话框时清空上一张图片，下次打开重新选择
      option.img = ''
    }
  }
)

function chooseImage(event) {
  const file = event.target.files && event.target.files[0]
  if (!file) {
    return
  }
  const reader = new FileReader()
  reader.onload = () => {
    option.img = reader.result
    nextTick(() => {
      // 等裁剪组件渲染完成后重新初始化裁剪框
      cropper.value && cropper.value.refresh && cropper.value.refresh()
    })
  }
  reader.readAsDataURL(file)
  event.target.value = ''
}

function close() {
  emit('update:modelValue', false)
}

function uploadCrop() {
  if (!option.img) {
    ElMessage.warning('请先选择图片')
    return
  }
  if (!cropper.value) {
    return
  }
  uploading.value = true
  cropper.value.getCropData(async (base64) => {
    try {
      const blob = await (await fetch(base64)).blob()
      const formData = new FormData()
      formData.append('file', blob, 'thumbnail.jpg')
      const response = await axios({
        method: 'post',
        url: props.avatar ? '/api/user/avatar' : '/api/article/upload',
        data: formData
      })
      if (response.data.success) {
        emit('cropped', props.avatar ? response.data.map.data.avatar : response.data.map.url)
        ElMessage.success('图片上传成功')
        close()
      } else {
        ElMessage.error(response.data.msg || '上传失败')
      }
    } catch (error) {
      ElMessage.error('上传失败，请检查后端是否启动')
    } finally {
      uploading.value = false
    }
  })
}
</script>

<template>
  <el-dialog
    :model-value="modelValue"
    :title="avatar ? '头像裁剪' : '文章标题图片裁剪'"
    width="640px"
    :close-on-click-modal="false"
    @update:model-value="emit('update:modelValue', $event)"
  >
    <el-row>
      <el-col :span="24">
        <input type="file" accept="image/*" @change="chooseImage" />
      </el-col>
    </el-row>
    <el-row>
      <el-col :span="24">
        <div class="cropper-box">
          <VueCropper
            v-if="option.img"
            ref="cropper"
            :img="option.img"
            :auto-crop="true"
            :auto-crop-width="option.autoCropWidth"
            :auto-crop-height="option.autoCropHeight"
            :fixed-box="option.fixedBox"
            :fixed="option.fixed"
            :fixed-number="option.fixedNumber"
            :center-box="option.centerBox"
            :output-type="option.outputType"
            :info="true"
            :can-move="true"
          />
          <div v-else class="cropper-empty">请选择一张图片，拖动鼠标选择裁剪区域</div>
        </div>
      </el-col>
    </el-row>
    <template #footer>
      <span class="dialog-footer">
        <el-button @click="close">取消</el-button>
        <el-button type="primary" :loading="uploading" @click="uploadCrop">裁剪并上传</el-button>
      </span>
    </template>
  </el-dialog>
</template>

<style scoped>
.cropper-box {
  margin-top: 12px;
  width: 600px;
  height: 336px;
  background: #f5f7fa;
}

.cropper-empty {
  display: flex;
  align-items: center;
  justify-content: center;
  height: 100%;
  color: #909399;
  font-size: 14px;
}

.dialog-footer {
  display: inline-flex;
  gap: 10px;
}
</style>

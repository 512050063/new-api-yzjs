import { ref } from 'vue'
import { ElMessage } from 'element-plus'

export function useMediaUpload() {
  const uploading = ref(false)
  const uploadedUrls = ref<string[]>([])

  const ACCEPTED_TYPES = ['image/jpeg', 'image/png', 'image/webp']
  const MAX_SIZE = 5 * 1024 * 1024 // 5MB

  function validateFile(file: File): boolean {
    if (!ACCEPTED_TYPES.includes(file.type)) {
      ElMessage.error('仅支持 JPEG、PNG、WebP 格式的图片')
      return false
    }

    if (file.size > MAX_SIZE) {
      ElMessage.error('图片大小不能超过 5MB')
      return false
    }

    return true
  }

  async function compressImage(file: File, quality = 0.8): Promise<string> {
    return new Promise((resolve, reject) => {
      const reader = new FileReader()
      reader.onload = (e) => {
        const img = new Image()
        img.onload = () => {
          const canvas = document.createElement('canvas')
          let width = img.width
          let height = img.height

          // 如果图片尺寸过大，进行缩放
          const MAX_DIMENSION = 1920
          if (width > MAX_DIMENSION || height > MAX_DIMENSION) {
            if (width > height) {
              height = (height / width) * MAX_DIMENSION
              width = MAX_DIMENSION
            } else {
              width = (width / height) * MAX_DIMENSION
              height = MAX_DIMENSION
            }
          }

          canvas.width = width
          canvas.height = height
          const ctx = canvas.getContext('2d')
          if (!ctx) {
            reject(new Error('Failed to get canvas context'))
            return
          }

          ctx.drawImage(img, 0, 0, width, height)
          const dataUrl = canvas.toDataURL(file.type, quality)
          resolve(dataUrl)
        }
        img.onerror = () => reject(new Error('Failed to load image'))
        img.src = e.target?.result as string
      }
      reader.onerror = () => reject(new Error('Failed to read file'))
      reader.readAsDataURL(file)
    })
  }

  async function handleFileSelect(event: Event): Promise<void> {
    const input = event.target as HTMLInputElement
    const files = input.files
    if (!files || files.length === 0) return

    uploading.value = true

    try {
      for (let i = 0; i < files.length; i++) {
        const file = files[i]
        if (!validateFile(file)) continue

        const compressedUrl = await compressImage(file)
        uploadedUrls.value.push(compressedUrl)
      }
    } catch (error) {
      console.error('Image compression failed:', error)
      ElMessage.error('图片处理失败')
    } finally {
      uploading.value = false
      // 清空 input 值，允许重复选择同一文件
      input.value = ''
    }
  }

  function removeImage(index: number) {
    uploadedUrls.value.splice(index, 1)
  }

  function clearImages() {
    uploadedUrls.value = []
  }

  return {
    uploading,
    uploadedUrls,
    handleFileSelect,
    removeImage,
    clearImages,
  }
}

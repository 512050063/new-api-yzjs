import { ref } from 'vue'
import { ElMessage } from 'element-plus'

export interface UploadedFile {
  name: string
  size: number
  type: string
  content: string // base64 for images, text content for documents
  isImage: boolean
}

export function useFileUpload() {
  const uploading = ref(false)
  const uploadedFiles = ref<UploadedFile[]>([])

  const MAX_SIZE = 10 * 1024 * 1024 // 10MB
  const IMAGE_TYPES = ['image/jpeg', 'image/png', 'image/webp', 'image/gif', 'image/bmp', 'image/svg+xml']

  function isImageFile(file: File): boolean {
    return IMAGE_TYPES.includes(file.type)
  }

  function validateFile(file: File): boolean {
    if (file.size > MAX_SIZE) {
      ElMessage.error(`文件 "${file.name}" 大小不能超过 10MB`)
      return false
    }
    return true
  }

  function formatFileSize(bytes: number): string {
    if (bytes < 1024) return bytes + ' B'
    if (bytes < 1024 * 1024) return (bytes / 1024).toFixed(1) + ' KB'
    return (bytes / (1024 * 1024)).toFixed(1) + ' MB'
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

  async function readTextFile(file: File): Promise<string> {
    return new Promise((resolve, reject) => {
      const reader = new FileReader()
      reader.onload = (e) => {
        const text = e.target?.result as string
        resolve(text)
      }
      reader.onerror = () => reject(new Error('Failed to read file'))
      reader.readAsText(file)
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

        const isImage = isImageFile(file)
        let content = ''

        if (isImage) {
          content = await compressImage(file)
        } else {
          content = await readTextFile(file)
        }

        uploadedFiles.value.push({
          name: file.name,
          size: file.size,
          type: file.type,
          content,
          isImage,
        })
      }
    } catch (error) {
      console.error('File processing failed:', error)
      ElMessage.error('文件处理失败')
    } finally {
      uploading.value = false
      input.value = ''
    }
  }

  function removeFile(index: number) {
    uploadedFiles.value.splice(index, 1)
  }

  function clearFiles() {
    uploadedFiles.value = []
  }

  return {
    uploading,
    uploadedFiles,
    handleFileSelect,
    removeFile,
    clearFiles,
    formatFileSize,
  }
}

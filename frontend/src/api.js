import axios from 'axios'

const baseURL = '/api'

const instance = axios.create({
  baseURL,
  timeout: 10000
})

export const authApi = {
  login(data) {
    return instance.post('/auth/login', data)
  }
}

export const studentApi = {
  getAll() {
    return instance.get('/students')
  },
  getById(id) {
    return instance.get(`/students/${id}`)
  },
  create(data) {
    return instance.post('/students', data)
  },
  update(id, data) {
    return instance.put(`/students/${id}`, data)
  },
  delete(id) {
    return instance.delete(`/students/${id}`)
  }
}

export const teacherApi = {
  getAll() {
    return instance.get('/teachers')
  },
  getById(id) {
    return instance.get(`/teachers/${id}`)
  },
  create(data) {
    return instance.post('/teachers', data)
  },
  update(id, data) {
    return instance.put(`/teachers/${id}`, data)
  },
  delete(id) {
    return instance.delete(`/teachers/${id}`)
  }
}

export const topicApi = {
  getAll() {
    return instance.get('/topics')
  },
  getById(id) {
    return instance.get(`/topics/${id}`)
  },
  getByTeacherId(id) {
    return instance.get(`/topics/teacher/${id}`)
  },
  getByStatus(status) {
    return instance.get(`/topics/status/${status}`)
  },
  create(data) {
    return instance.post('/topics', data)
  },
  update(id, data) {
    return instance.put(`/topics/${id}`, data)
  },
  updateStatus(id, status) {
    return instance.put(`/topics/${id}/status?status=${status}`)
  },
  delete(id) {
    return instance.delete(`/topics/${id}`)
  }
}

export const selectionApi = {
  getAll() {
    return instance.get('/selections')
  },
  getById(id) {
    return instance.get(`/selections/${id}`)
  },
  getByStudentId(id) {
    return instance.get(`/selections/student/${id}`)
  },
  getByTopicId(id) {
    return instance.get(`/selections/topic/${id}`)
  },
  create(data) {
    return instance.post('/selections', data)
  },
  accept(id) {
    return instance.put(`/selections/${id}/accept`)
  },
  reject(id) {
    return instance.put(`/selections/${id}/reject`)
  },
  delete(id) {
    return instance.delete(`/selections/${id}`)
  }
}

export const fileApi = {
  upload(file, relatedId, relatedType, uploaderId, uploaderType) {
    const formData = new FormData()
    formData.append('file', file)
    if (relatedId) formData.append('relatedId', relatedId)
    if (relatedType) formData.append('relatedType', relatedType)
    if (uploaderId) formData.append('uploaderId', uploaderId)
    if (uploaderType) formData.append('uploaderType', uploaderType)
    return instance.post('/files/upload', formData, {
      headers: { 'Content-Type': 'multipart/form-data' }
    })
  },
  download(fileId) {
    return instance.get(`/files/download/${fileId}`, { responseType: 'blob' })
  },
  getByRelated(relatedId, relatedType) {
    return instance.get(`/files/related?relatedId=${relatedId}&relatedType=${relatedType}`)
  },
  getByUploader(uploaderId, uploaderType) {
    return instance.get(`/files/uploader?uploaderId=${uploaderId}&uploaderType=${uploaderType}`)
  },
  delete(fileId) {
    return instance.delete(`/files/${fileId}`)
  }
}

export const notificationApi = {
  getNotifications(userId, userType) {
    return instance.get(`/notifications?userId=${userId}&userType=${userType}`)
  },
  getUnreadNotifications(userId, userType) {
    return instance.get(`/notifications/unread?userId=${userId}&userType=${userType}`)
  },
  getUnreadCount(userId, userType) {
    return instance.get(`/notifications/unread/count?userId=${userId}&userType=${userType}`)
  },
  markAsRead(notificationId) {
    return instance.put(`/notifications/${notificationId}/read`)
  },
  markAllAsRead(userId, userType) {
    return instance.put(`/notifications/all/read?userId=${userId}&userType=${userType}`)
  },
  delete(notificationId) {
    return instance.delete(`/notifications/${notificationId}`)
  }
}

export const announcementApi = {
  create(data) {
    return instance.post('/announcements', data)
  },
  getAll() {
    return instance.get('/announcements')
  },
  getEssential() {
    return instance.get('/announcements/essential')
  },
  getById(id) {
    return instance.get(`/announcements/${id}`)
  },
  update(id, data) {
    return instance.put(`/announcements/${id}`, data)
  },
  delete(id) {
    return instance.delete(`/announcements/${id}`)
  }
}

export const statisticsApi = {
  getDashboard() {
    return instance.get('/statistics/dashboard')
  },
  getCategoryStatistics() {
    return instance.get('/statistics/categories')
  },
  getTeacherWorkload() {
    return instance.get('/statistics/teachers/workload')
  },
  getMonthlyTrend() {
    return instance.get('/statistics/trend/monthly')
  },
  getSelectionStatus() {
    return instance.get('/statistics/selection/status')
  }
}

export const operationLogApi = {
  getLogs(page = 0, size = 20) {
    return instance.get(`/logs?page=${page}&size=${size}`)
  },
  getByUser(userId) {
    return instance.get(`/logs/user/${userId}`)
  },
  getByModule(module) {
    return instance.get(`/logs/module/${module}`)
  },
  search(params) {
    return instance.get('/logs/search', { params })
  },
  getStatistics() {
    return instance.get('/logs/statistics')
  }
}

export const similarityApi = {
  check(title, description, requirements) {
    return instance.post('/topics/similarity/check', { title, description, requirements })
  },
  findSimilar(topicId, threshold = 0.5) {
    return instance.get(`/topics/similarity/find/${topicId}?threshold=${threshold}`)
  }
}
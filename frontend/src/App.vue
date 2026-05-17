<template>
  <div class="app">
    <header class="header">
      <h1>🏋️ 健身课程预约系统</h1>
      <nav class="nav">
        <button v-for="tab in tabs" :key="tab.key"
                :class="['nav-btn', { active: activeTab === tab.key }]"
                @click="activeTab = tab.key">
          {{ tab.label }}
        </button>
      </nav>
    </header>

    <main class="main">
      <div v-show="activeTab === 'courses'" class="tab-content">
        <div class="card">
          <h2>课程管理</h2>
          <form @submit.prevent="createCourse" class="form">
            <div class="form-row">
              <input v-model="newCourse.name" placeholder="课程名称" required>
              <select v-model="newCourse.coachId" required>
                <option value="">选择教练</option>
                <option v-for="coach in coaches" :key="coach.id" :value="coach.id">
                  {{ coach.name }}
                </option>
              </select>
            </div>
            <div class="form-row">
              <input v-model="newCourse.venue" placeholder="场地" required>
              <input v-model.number="newCourse.maxCapacity" type="number" placeholder="最大容量" required>
            </div>
            <div class="form-row">
              <input v-model="newCourse.startTime" type="datetime-local" required>
              <input v-model="newCourse.endTime" type="datetime-local" required>
            </div>
            <button type="submit" class="btn-primary">创建课程</button>
          </form>
        </div>

        <div class="card">
          <h3>课程列表</h3>
          <div class="course-list">
            <div v-for="course in courses" :key="course.id" class="course-item">
              <div class="course-info">
                <h4>{{ course.name }}</h4>
                <p>👨‍🏫 教练: {{ course.coachName }}</p>
                <p>📍 场地: {{ course.venue }}</p>
                <p>🕐 时间: {{ formatTime(course.startTime) }} - {{ formatTime(course.endTime) }}</p>
                <div class="booking-status">
                  <div class="booking-progress">
                    <div class="progress-bar-small" :style="{ width: (course.currentBookings / course.maxCapacity * 100) + '%' }"></div>
                  </div>
                  <span class="booking-text">
                    👥 {{ course.currentBookings }}/{{ course.maxCapacity }}人
                  </span>
                </div>
                <div v-if="course.currentBookings >= course.maxCapacity" class="waitlist-badge">
                  🔥 已满员，当前候补 {{ course.waitlistCount }} 人排队中
                </div>
                <div v-else-if="course.waitlistCount > 0" class="waitlist-badge light">
                  📋 当前候补 {{ course.waitlistCount }} 人
                </div>
                <span :class="['status', course.status]">{{ getStatusText(course.status) }}</span>
              </div>
              <div class="course-actions">
                <select v-model="selectedMember" class="select-sm">
                  <option value="">选择会员</option>
                  <option v-for="member in members" :key="member.id" :value="member.id">
                    {{ member.name }}
                  </option>
                </select>
                <button @click="bookCourse(course.id)" class="btn-sm" :disabled="!selectedMember">预约</button>
                <button @click="deleteCourse(course.id)" class="btn-sm btn-danger">删除</button>
              </div>
            </div>
          </div>
        </div>
      </div>

      <div v-show="activeTab === 'bookings'" class="tab-content">
        <div class="card">
          <h2>会员预约</h2>
          <form @submit.prevent="submitBooking" class="form booking-form">
            <div class="form-row">
              <div class="form-group">
                <label>选择课程</label>
                <select v-model="bookingForm.courseId" required @change="onCourseChange">
                  <option value="">请选择课程</option>
                  <option v-for="course in courses" :key="course.id" :value="course.id">
                    {{ course.name }} ({{ course.coachName }})
                  </option>
                </select>
              </div>
              <div class="form-group">
                <label>选择会员</label>
                <select v-model="bookingForm.memberId" required @change="onMemberChange">
                  <option value="">请选择会员</option>
                  <option v-for="member in members" :key="member.id" :value="member.id">
                    {{ member.name }} ({{ member.level }})
                  </option>
                </select>
              </div>
            </div>
            
            <div v-if="selectedCourse" class="course-info-panel">
              <h4>📋 课程信息</h4>
              <p>📍 场地: {{ selectedCourse.venue }}</p>
              <p>🕐 时间: {{ formatTime(selectedCourse.startTime) }}</p>
              <p>👥 当前预约: {{ selectedCourse.currentBookings }}/{{ selectedCourse.maxCapacity }}</p>
              <p class="highlight">
                剩余名额: <strong>{{ selectedCourse.maxCapacity - selectedCourse.currentBookings }}</strong> 个
              </p>
              <div v-if="selectedCourse.currentBookings >= selectedCourse.maxCapacity" class="waitlist-notice">
                ⚠️ 课程已满员，预约将进入候补队列
              </div>
            </div>
            
            <div v-if="selectedMember" class="member-info-panel">
              <h4>👤 会员信息</h4>
              <p>⭐ 会员等级: {{ selectedMember.level }}</p>
              <p>🎟️ 剩余预约次数: <strong>{{ selectedMember.remainingBookings }}</strong> 次</p>
              <p>💯 信用分: {{ selectedMember.creditScore }} 分</p>
              <div v-if="selectedMember.remainingBookings <= 0" class="error-notice">
                ❌ 剩余预约次数不足，请先充值
              </div>
              <div v-else-if="selectedMember.level === '普通会员' && selectedCourse && (selectedCourse.maxCapacity - selectedCourse.currentBookings) <= 2 && (selectedCourse.maxCapacity - selectedCourse.currentBookings) > 0" class="warning-notice">
                ⚠️ 普通会员仅可预约剩余名额大于2的课程
              </div>
              <div v-else-if="selectedMember.level === '黄金会员' && selectedCourse && (selectedCourse.maxCapacity - selectedCourse.currentBookings) <= 1 && (selectedCourse.maxCapacity - selectedCourse.currentBookings) > 0" class="warning-notice">
                ⚠️ 黄金会员仅可预约剩余名额大于1的课程
              </div>
            </div>
            
            <button type="submit" class="btn-primary" :disabled="!canSubmitBooking">
              确认预约
            </button>
          </form>
        </div>

        <div class="card">
          <h3>预约记录</h3>
          <div class="booking-list">
            <div v-for="booking in bookings" :key="booking.id" class="booking-item">
              <div>
                <h4>{{ booking.courseName }}</h4>
                <p>👤 会员: {{ booking.memberName }}</p>
                <p>状态: {{ booking.status }}</p>
                <p>来源: {{ booking.isFromWaitlist ? '候补转正' : '直接预约' }}</p>
                <p>签到: {{ booking.isCheckedIn ? '✅ 已签到' : '❌ 未签到' }}</p>
              </div>
              <div class="booking-actions">
                <button v-if="booking.status === 'CONFIRMED' && !booking.isCheckedIn"
                        @click="checkIn(booking.courseId, booking.memberId)"
                        class="btn-sm btn-success">签到</button>
                <button v-if="booking.status === 'CONFIRMED'"
                        @click="cancelBooking(booking.id)"
                        class="btn-sm btn-danger">取消</button>
              </div>
            </div>
          </div>
        </div>

        <div class="card">
          <h3>🔄 候补预约队列</h3>
          <div v-if="waitlistEntries.length === 0" class="empty-state">
            <p>暂无候补预约记录</p>
          </div>
          <div v-else class="waitlist-list">
            <div v-for="entry in waitlistEntries" :key="entry.id" class="waitlist-item">
              <div class="waitlist-info">
                <div class="waitlist-header">
                  <h4>{{ getCourseName(entry.courseId) }}</h4>
                  <span :class="['waitlist-status', entry.status]">
                    {{ getWaitlistStatusText(entry.status) }}
                  </span>
                </div>
                <p>👤 会员: {{ entry.memberName }}</p>
                <p>📍 候补位置: <strong class="position-num">#{{ entry.queuePosition }}</strong></p>
                <p>🕐 加入时间: {{ formatTime(entry.addedTime) }}</p>
                <div v-if="entry.status === 'WAITING'" class="progress-hint">
                  <div class="progress-bar">
                    <div class="progress-fill" :style="{ width: getWaitlistProgress(entry.courseId, entry.queuePosition) + '%' }"></div>
                  </div>
                  <p class="progress-text">距离成功约需 {{ entry.queuePosition }} 人取消预约</p>
                </div>
              </div>
            </div>
          </div>
        </div>

        <div class="card">
          <h3>📝 签到与爽约记录</h3>
          <div class="record-tabs">
            <button class="record-tab active">全部记录</button>
            <button class="record-tab">✅ 已签到</button>
            <button class="record-tab">❌ 爽约记录</button>
          </div>
          <div v-if="checkInRecords.length === 0" class="empty-state">
            <p>暂无签到记录</p>
          </div>
          <div v-else class="checkin-list">
            <div v-for="record in checkInRecords" :key="record.id" 
                 :class="['checkin-item', record.isCheckedIn ? 'checked-in' : 'no-show']">
              <div class="checkin-icon">
                <span v-if="record.isCheckedIn">✅</span>
                <span v-else>❌</span>
              </div>
              <div class="checkin-info">
                <h4>{{ record.courseName }}</h4>
                <p>👤 会员: {{ record.memberName }}</p>
                <p>📅 课程时间: {{ formatTime(record.createdAt) }}</p>
                <p v-if="record.checkInTime">🕐 签到时间: {{ formatTime(record.checkInTime) }}</p>
                <div v-if="!record.isCheckedIn && record.remarks" class="penalty-box">
                  <span class="penalty-icon">⚡</span>
                  <span class="penalty-text">{{ record.remarks }}</span>
                </div>
              </div>
              <div class="checkin-status">
                <span :class="['status-badge', record.isCheckedIn ? 'success' : 'danger']">
                  {{ record.isCheckedIn ? '已签到' : '未签到' }}
                </span>
              </div>
            </div>
          </div>
        </div>
      </div>

      <div v-show="activeTab === 'members'" class="tab-content">
        <div class="card">
          <h2>会员列表</h2>
          <div class="member-list">
            <div v-for="member in members" :key="member.id" class="member-item">
              <div class="member-header">
                <h4>{{ member.name }}</h4>
                <span :class="['credit-badge', getCreditLevel(member.creditScore)]">
                  信用分: {{ member.creditScore }}
                </span>
              </div>
              <div class="member-details">
                <div class="detail-row">
                  <span>📱 手机号:</span>
                  <span>{{ member.phone }}</span>
                </div>
                <div class="detail-row">
                  <span>⭐ 会员等级:</span>
                  <span>{{ member.level }}</span>
                </div>
                <div class="detail-row">
                  <span>🎟️ 剩余预约次数:</span>
                  <span class="highlight-num">{{ member.remainingBookings }}次</span>
                </div>
                <div class="detail-row">
                  <span>❌ 累计爽约次数:</span>
                  <span class="danger-num">{{ member.totalNoShows || 0 }}次</span>
                </div>
              </div>
              
              <div class="member-stats">
                <div class="stat-item">
                  <div class="stat-circle" :style="{ background: getCreditColor(member.creditScore) }">
                    {{ member.creditScore }}
                  </div>
                  <span>信用分</span>
                </div>
                <div class="stat-item">
                  <div class="stat-circle" style="background: linear-gradient(135deg, #667eea 0%, #764ba2 100%)">
                    {{ getMemberCheckInCount(member.id) }}
                  </div>
                  <span>签到次数</span>
                </div>
                <div class="stat-item">
                  <div class="stat-circle" style="background: linear-gradient(135deg, #ff9800 0%, #f57c00 100%)">
                    {{ getMemberNoShowCount(member.id) }}
                  </div>
                  <span>爽约次数</span>
                </div>
              </div>

              <div v-if="getMemberRecords(member.id).length > 0" class="member-records">
                <h5>📋 近期记录</h5>
                <div class="mini-records">
                  <div v-for="record in getMemberRecords(member.id).slice(0, 3)" :key="record.id" class="mini-record">
                    <span class="mini-icon">{{ record.isCheckedIn ? '✅' : '❌' }}</span>
                    <span class="mini-text">{{ record.courseName }}</span>
                    <span class="mini-date">{{ formatShortDate(record.createdAt) }}</span>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>

      <div v-show="activeTab === 'coaches'" class="tab-content">
        <div class="card">
          <h2>教练管理</h2>
          <div class="coach-list">
            <div v-for="coach in coaches" :key="coach.id" class="coach-item">
              <div>
                <h4>{{ coach.name }}</h4>
                <p>📱 {{ coach.phone }}</p>
                <p>🎯 专长: {{ coach.specialty }}</p>
                <p>⭐ 评分: {{ coach.rating.toFixed(1) }}</p>
              </div>
              <div class="coach-actions">
                <input type="datetime-local" v-model="leaveDate" class="input-sm">
                <button @click="coachLeave(coach.id)" class="btn-sm">请假</button>
                <select v-model="ratings[coach.id]" @change="rateCoach(coach.id)" class="select-sm">
                  <option value="">评分</option>
                  <option v-for="n in 5" :key="n" :value="n">{{ n }}星</option>
                </select>
              </div>
            </div>
          </div>
        </div>
      </div>

      <div v-show="activeTab === 'statistics'" class="tab-content">
        <div class="stats-grid">
          <div class="stat-card main-stat">
            <div class="main-stat-icon">📊</div>
            <h3>课程满座率</h3>
            <div class="progress-large">
              <div class="progress-bar-large" :style="{ width: statistics.occupancyRate + '%' }"></div>
            </div>
            <p class="stat-value-large">{{ statistics.occupancyRate }}%</p>
            <p class="stat-desc">所有课程的平均满座率</p>
          </div>
          <div class="stat-card">
            <h3>❌ 爽约率</h3>
            <p class="stat-value">{{ statistics.noShowRate }}%</p>
            <p class="stat-mini">会员未签到比例</p>
          </div>
          <div class="stat-card">
            <h3>⭐ 教练平均评分</h3>
            <p class="stat-value">{{ statistics.averageCoachRating }}</p>
            <p class="stat-mini">满分5分</p>
          </div>
          <div class="stat-card">
            <h3>📚 总课程数</h3>
            <p class="stat-value">{{ statistics.totalCourses }}</p>
            <p class="stat-mini">已创建课程总数</p>
          </div>
        </div>

        <div class="card">
          <h3>📈 各课程满座率详情</h3>
          <div class="course-stats-list">
            <div v-for="course in sortedCourses" :key="course.id" class="course-stat-item">
              <div class="course-stat-header">
                <h4>{{ course.name }}</h4>
                <span :class="['rate-badge', getRateLevel(getOccupancyRate(course))]">
                  {{ getOccupancyRate(course) }}%
                </span>
              </div>
              <div class="course-stat-info">
                <span>👨‍🏫 {{ course.coachName }}</span>
                <span>📍 {{ course.venue }}</span>
              </div>
              <div class="rate-progress-container">
                <div class="rate-progress-bar" :style="{ width: getOccupancyRate(course) + '%', background: getRateColor(getOccupancyRate(course)) }"></div>
              </div>
              <div class="rate-stats-row">
                <span class="rate-stat">已预约: <strong>{{ course.currentBookings }}</strong></span>
                <span class="rate-stat">总容量: <strong>{{ course.maxCapacity }}</strong></span>
                <span class="rate-stat">候补: <strong>{{ course.waitlistCount || 0 }}</strong></span>
              </div>
            </div>
          </div>
        </div>

        <div class="card">
          <h3>🎯 满座率分布</h3>
          <div class="distribution-chart">
            <div class="dist-item">
              <div class="dist-bar" :style="{ height: getCourseCountByRange(90, 101) * 30 + 'px', background: '#4caf50' }"></div>
              <span class="dist-label">90-100%</span>
              <span class="dist-count">{{ getCourseCountByRange(90, 101) }}</span>
            </div>
            <div class="dist-item">
              <div class="dist-bar" :style="{ height: getCourseCountByRange(70, 90) * 30 + 'px', background: '#667eea' }"></div>
              <span class="dist-label">70-90%</span>
              <span class="dist-count">{{ getCourseCountByRange(70, 90) }}</span>
            </div>
            <div class="dist-item">
              <div class="dist-bar" :style="{ height: getCourseCountByRange(50, 70) * 30 + 'px', background: '#ff9800' }"></div>
              <span class="dist-label">50-70%</span>
              <span class="dist-count">{{ getCourseCountByRange(50, 70) }}</span>
            </div>
            <div class="dist-item">
              <div class="dist-bar" :style="{ height: getCourseCountByRange(0, 50) * 30 + 'px', background: '#f44336' }"></div>
              <span class="dist-label">0-50%</span>
              <span class="dist-count">{{ getCourseCountByRange(0, 50) }}</span>
            </div>
          </div>
        </div>
      </div>
    </main>
  </div>
</template>

<script>
import { ref, onMounted, computed } from 'vue'
import { api } from './api.js'

export default {
  name: 'App',
  setup() {
    const activeTab = ref('courses')
    const tabs = [
      { key: 'courses', label: '课程管理' },
      { key: 'bookings', label: '预约管理' },
      { key: 'members', label: '会员列表' },
      { key: 'coaches', label: '教练管理' },
      { key: 'statistics', label: '数据统计' }
    ]

    const courses = ref([])
    const members = ref([])
    const coaches = ref([])
    const bookings = ref([])
    const waitlistEntries = ref([])
    const checkInRecords = ref([])
    const statistics = ref({})
    const ratings = ref({})
    const selectedMember = ref('')
    const leaveDate = ref('')
    
    const bookingForm = ref({
      courseId: '',
      memberId: ''
    })

    const newCourse = ref({
      name: '',
      coachId: '',
      venue: '',
      maxCapacity: 10,
      startTime: '',
      endTime: ''
    })

    const loadData = async () => {
      try {
        const [coursesRes, membersRes, coachesRes, bookingsRes, waitlistRes, checkInsRes, statsRes] = await Promise.all([
          api.getCourses(),
          api.getMembers(),
          api.getCoaches(),
          api.getBookings(),
          api.getAllWaitlist(),
          api.getCheckIns(),
          api.getStatistics()
        ])
        courses.value = coursesRes.data.data || []
        members.value = membersRes.data.data || []
        coaches.value = coachesRes.data.data || []
        bookings.value = bookingsRes.data.data || []
        waitlistEntries.value = waitlistRes.data.data || []
        checkInRecords.value = checkInsRes.data.data || []
        statistics.value = statsRes.data.data || {}
      } catch (e) {
        console.error('加载数据失败', e)
      }
    }

    const createCourse = async () => {
      try {
        await api.createCourse(newCourse.value)
        alert('课程创建成功！')
        newCourse.value = { name: '', coachId: '', venue: '', maxCapacity: 10, startTime: '', endTime: '' }
        loadData()
      } catch (e) {
        alert(e.response?.data?.message || '创建失败')
      }
    }

    const deleteCourse = async (id) => {
      if (confirm('确定删除此课程？')) {
        await api.deleteCourse(id)
        loadData()
      }
    }

    const bookCourse = async (courseId) => {
      try {
        const res = await api.bookCourse(courseId, selectedMember.value)
        alert(res.data.message)
        selectedMember.value = ''
        loadData()
      } catch (e) {
        alert(e.response?.data?.message || '预约失败')
      }
    }

    const cancelBooking = async (id) => {
      if (confirm('确定取消预约？')) {
        const res = await api.cancelBooking(id)
        alert(res.data.message)
        loadData()
      }
    }

    const checkIn = async (courseId, memberId) => {
      const res = await api.checkIn(courseId, memberId)
      alert(res.data.message)
      loadData()
    }

    const coachLeave = async (id) => {
      const res = await api.coachLeave(id, leaveDate.value)
      alert(res.data.message)
      leaveDate.value = ''
      loadData()
    }

    const rateCoach = async (id) => {
      if (ratings.value[id]) {
        await api.rateCoach(id, ratings.value[id])
        alert('评分成功！')
        loadData()
      }
    }

    const selectedCourse = ref(null)
    const selectedBookingMember = ref(null)

    const onCourseChange = () => {
      if (bookingForm.value.courseId) {
        selectedCourse.value = courses.value.find(c => c.id === bookingForm.value.courseId)
      } else {
        selectedCourse.value = null
      }
    }

    const onMemberChange = () => {
      if (bookingForm.value.memberId) {
        selectedBookingMember.value = members.value.find(m => m.id === bookingForm.value.memberId)
      } else {
        selectedBookingMember.value = null
      }
    }

    const canSubmitBooking = computed(() => {
      if (!bookingForm.value.courseId || !bookingForm.value.memberId) {
        return false
      }
      if (!selectedBookingMember.value) return false
      if (selectedBookingMember.value.remainingBookings <= 0) return false
      
      if (selectedCourse.value) {
        const availableSlots = selectedCourse.value.maxCapacity - selectedCourse.value.currentBookings
        if (selectedBookingMember.value.level === '普通会员' && availableSlots <= 2 && availableSlots > 0) {
          return false
        }
        if (selectedBookingMember.value.level === '黄金会员' && availableSlots <= 1 && availableSlots > 0) {
          return false
        }
      }
      return true
    })

    const submitBooking = async () => {
      try {
        const res = await api.bookCourse(bookingForm.value.courseId, bookingForm.value.memberId)
        alert('预约成功！' + (res.data.data.queuePosition ? ` 当前候补位置：第${res.data.data.queuePosition}位` : ''))
        bookingForm.value = { courseId: '', memberId: '' }
        selectedCourse.value = null
        selectedBookingMember.value = null
        loadData()
      } catch (e) {
        alert(e.response?.data?.message || '预约失败')
      }
    }

    const formatTime = (time) => {
      return new Date(time).toLocaleString('zh-CN')
    }

    const getStatusText = (status) => {
      const map = { SCHEDULED: '待开始', COMPLETED: '已完成', CANCELLED: '已取消' }
      return map[status] || status
    }

    const getCourseName = (courseId) => {
      const course = courses.value.find(c => c.id === courseId)
      return course ? course.name : '未知课程'
    }

    const getWaitlistStatusText = (status) => {
      const map = { WAITING: '等待中', CONVERTED: '已转正', EXPIRED: '已过期' }
      return map[status] || status
    }

    const getWaitlistProgress = (courseId, position) => {
      const course = courses.value.find(c => c.id === courseId)
      if (!course) return 0
      const totalWaiters = course.waitlistCount || 1
      return Math.max(0, Math.min(100, ((totalWaiters - position + 1) / totalWaiters) * 100))
    }

    const getCreditLevel = (score) => {
      if (score >= 90) return 'excellent'
      if (score >= 80) return 'good'
      if (score >= 60) return 'normal'
      return 'bad'
    }

    const getCreditColor = (score) => {
      if (score >= 90) return 'linear-gradient(135deg, #4caf50 0%, #2e7d32 100%)'
      if (score >= 80) return 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)'
      if (score >= 60) return 'linear-gradient(135deg, #ff9800 0%, #f57c00 100%)'
      return 'linear-gradient(135deg, #f44336 0%, #c62828 100%)'
    }

    const getMemberCheckInCount = (memberId) => {
      return checkInRecords.value.filter(r => r.memberId === memberId && r.isCheckedIn).length
    }

    const getMemberNoShowCount = (memberId) => {
      return checkInRecords.value.filter(r => r.memberId === memberId && !r.isCheckedIn).length
    }

    const getMemberRecords = (memberId) => {
      return checkInRecords.value.filter(r => r.memberId === memberId)
    }

    const formatShortDate = (dateStr) => {
      const date = new Date(dateStr)
      return `${date.getMonth() + 1}/${date.getDate()}`
    }

    const sortedCourses = computed(() => {
      return [...courses.value].sort((a, b) => getOccupancyRate(b) - getOccupancyRate(a))
    })

    const getOccupancyRate = (course) => {
      if (!course || course.maxCapacity === 0) return 0
      return Math.round((course.currentBookings / course.maxCapacity) * 100)
    }

    const getRateLevel = (rate) => {
      if (rate >= 90) return 'excellent'
      if (rate >= 70) return 'good'
      if (rate >= 50) return 'normal'
      return 'low'
    }

    const getRateColor = (rate) => {
      if (rate >= 90) return 'linear-gradient(90deg, #4caf50 0%, #2e7d32 100%)'
      if (rate >= 70) return 'linear-gradient(90deg, #667eea 0%, #764ba2 100%)'
      if (rate >= 50) return 'linear-gradient(90deg, #ff9800 0%, #f57c00 100%)'
      return 'linear-gradient(90deg, #f44336 0%, #c62828 100%)'
    }

    const getCourseCountByRange = (min, max) => {
      return courses.value.filter(c => {
        const rate = getOccupancyRate(c)
        return rate >= min && rate < max
      }).length
    }

    onMounted(loadData)

    return {
      activeTab, tabs, courses, members, coaches, bookings, waitlistEntries, checkInRecords, statistics,
      newCourse, selectedMember, ratings, leaveDate,
      bookingForm, selectedCourse, selectedMember: selectedBookingMember,
      createCourse, deleteCourse, bookCourse, cancelBooking, checkIn,
      coachLeave, rateCoach, formatTime, getStatusText, getCourseName,
      onCourseChange, onMemberChange, canSubmitBooking, submitBooking,
      getWaitlistStatusText, getWaitlistProgress,
      getCreditLevel, getCreditColor, getMemberCheckInCount, getMemberNoShowCount,
      getMemberRecords, formatShortDate,
      sortedCourses, getOccupancyRate, getRateLevel, getRateColor, getCourseCountByRange
    }
  }
}
</script>

<style scoped>
.app {
  min-height: 100vh;
}

.header {
  background: rgba(255, 255, 255, 0.95);
  padding: 20px 40px;
  box-shadow: 0 2px 20px rgba(0, 0, 0, 0.1);
}

.header h1 {
  color: #667eea;
  margin-bottom: 15px;
}

.nav {
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
}

.nav-btn {
  padding: 10px 20px;
  border: none;
  background: #f0f0f0;
  border-radius: 8px;
  cursor: pointer;
  font-size: 14px;
  transition: all 0.3s;
}

.nav-btn.active {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
}

.main {
  padding: 30px 40px;
}

.card {
  background: white;
  border-radius: 16px;
  padding: 25px;
  margin-bottom: 20px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.1);
}

.card h2, .card h3 {
  color: #333;
  margin-bottom: 20px;
}

.form {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.form-row {
  display: flex;
  gap: 15px;
  flex-wrap: wrap;
}

.form-group {
  flex: 1;
  min-width: 250px;
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.form-group label {
  font-weight: 600;
  color: #555;
  font-size: 14px;
}

.form-row input, .form-row select, .form-group select {
  padding: 12px;
  border: 2px solid #e0e0e0;
  border-radius: 8px;
  font-size: 14px;
  width: 100%;
}

.form-row input:focus, .form-row select:focus, .form-group select:focus {
  outline: none;
  border-color: #667eea;
}

.course-info-panel, .member-info-panel {
  background: linear-gradient(135deg, #f5f7fa 0%, #e4e8f0 100%);
  border-radius: 12px;
  padding: 20px;
  margin: 10px 0;
}

.course-info-panel h4, .member-info-panel h4 {
  color: #333;
  margin-bottom: 12px;
  font-size: 16px;
}

.course-info-panel p, .member-info-panel p {
  margin: 8px 0;
  color: #555;
  font-size: 14px;
}

.highlight {
  background: #e8f5e9;
  padding: 8px 12px;
  border-radius: 6px;
  color: #2e7d32 !important;
  font-weight: 600;
}

.highlight strong {
  font-size: 18px;
  color: #1b5e20;
}

.waitlist-notice {
  background: #fff3e0;
  color: #ef6c00;
  padding: 12px;
  border-radius: 8px;
  margin-top: 15px;
  font-weight: 500;
}

.error-notice {
  background: #ffebee;
  color: #c62828;
  padding: 12px;
  border-radius: 8px;
  margin-top: 15px;
  font-weight: 500;
}

.warning-notice {
  background: #fff8e1;
  color: #ff8f00;
  padding: 12px;
  border-radius: 8px;
  margin-top: 15px;
  font-weight: 500;
}

.btn-primary:disabled {
  opacity: 0.5;
  cursor: not-allowed;
  background: #ccc;
}

.empty-state {
  text-align: center;
  padding: 40px 20px;
  color: #999;
  font-size: 16px;
}

.waitlist-list {
  display: grid;
  gap: 15px;
}

.waitlist-item {
  background: linear-gradient(135deg, #fff8e1 0%, #ffecb3 100%);
  border-radius: 12px;
  padding: 20px;
  border-left: 4px solid #ff9800;
}

.waitlist-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.waitlist-header h4 {
  margin: 0;
  color: #e65100;
  font-size: 16px;
}

.waitlist-status {
  padding: 4px 12px;
  border-radius: 20px;
  font-size: 12px;
  font-weight: 600;
}

.waitlist-status.WAITING {
  background: #ffe0b2;
  color: #ef6c00;
}

.waitlist-status.CONVERTED {
  background: #c8e6c9;
  color: #2e7d32;
}

.waitlist-status.EXPIRED {
  background: #ffcdd2;
  color: #c62828;
}

.waitlist-info p {
  margin: 8px 0;
  color: #5d4037;
  font-size: 14px;
}

.position-num {
  color: #e65100;
  font-size: 18px;
}

.progress-hint {
  margin-top: 15px;
  padding-top: 15px;
  border-top: 1px solid rgba(255, 152, 0, 0.3);
}

.progress-bar {
  width: 100%;
  height: 8px;
  background: rgba(255, 152, 0, 0.2);
  border-radius: 4px;
  overflow: hidden;
  margin-bottom: 8px;
}

.progress-fill {
  height: 100%;
  background: linear-gradient(90deg, #ff9800 0%, #ff5722 100%);
  border-radius: 4px;
  transition: width 0.3s ease;
}

.progress-text {
  text-align: center;
  color: #ef6c00 !important;
  font-size: 12px !important;
  font-weight: 500;
}

.booking-status {
  display: flex;
  align-items: center;
  gap: 12px;
  margin: 10px 0;
  padding: 8px 12px;
  background: #f5f5f5;
  border-radius: 8px;
}

.booking-progress {
  flex: 1;
  height: 8px;
  background: #e0e0e0;
  border-radius: 4px;
  overflow: hidden;
}

.progress-bar-small {
  height: 100%;
  background: linear-gradient(90deg, #667eea 0%, #764ba2 100%);
  border-radius: 4px;
  transition: width 0.3s ease;
}

.booking-text {
  font-size: 14px;
  color: #555;
  font-weight: 500;
  white-space: nowrap;
}

.waitlist-badge {
  display: inline-block;
  padding: 8px 16px;
  background: linear-gradient(135deg, #ff9800 0%, #f57c00 100%);
  color: white;
  border-radius: 20px;
  font-size: 13px;
  font-weight: 600;
  margin: 8px 0;
  box-shadow: 0 2px 8px rgba(255, 152, 0, 0.3);
}

.waitlist-badge.light {
  background: linear-gradient(135deg, #fff3e0 0%, #ffe0b2 100%);
  color: #ef6c00;
  box-shadow: none;
}

.record-tabs {
  display: flex;
  gap: 10px;
  margin-bottom: 20px;
}

.record-tab {
  padding: 8px 20px;
  border: none;
  background: #f5f5f5;
  border-radius: 20px;
  cursor: pointer;
  font-size: 14px;
  transition: all 0.3s;
}

.record-tab.active {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
}

.checkin-list {
  display: grid;
  gap: 15px;
}

.checkin-item {
  display: flex;
  align-items: center;
  gap: 15px;
  padding: 20px;
  border-radius: 12px;
  background: #fafafa;
  border-left: 4px solid #e0e0e0;
}

.checkin-item.checked-in {
  background: linear-gradient(135deg, #e8f5e9 0%, #c8e6c9 100%);
  border-left-color: #4caf50;
}

.checkin-item.no-show {
  background: linear-gradient(135deg, #ffebee 0%, #ffcdd2 100%);
  border-left-color: #f44336;
}

.checkin-icon {
  font-size: 32px;
  line-height: 1;
}

.checkin-info {
  flex: 1;
}

.checkin-info h4 {
  margin: 0 0 8px 0;
  color: #333;
  font-size: 16px;
}

.checkin-info p {
  margin: 4px 0;
  color: #666;
  font-size: 14px;
}

.penalty-box {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  margin-top: 8px;
  padding: 6px 12px;
  background: rgba(244, 67, 54, 0.1);
  border-radius: 6px;
  border: 1px solid rgba(244, 67, 54, 0.3);
}

.penalty-icon {
  font-size: 16px;
}

.penalty-text {
  font-size: 13px;
  color: #c62828;
  font-weight: 500;
}

.checkin-status {
  flex-shrink: 0;
}

.status-badge {
  padding: 6px 16px;
  border-radius: 20px;
  font-size: 13px;
  font-weight: 600;
}

.status-badge.success {
  background: #4caf50;
  color: white;
}

.status-badge.danger {
  background: #f44336;
  color: white;
}

.member-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 15px;
}

.member-header h4 {
  margin: 0;
  color: #333;
  font-size: 18px;
}

.credit-badge {
  padding: 6px 16px;
  border-radius: 20px;
  font-size: 14px;
  font-weight: 600;
  color: white;
}

.credit-badge.excellent {
  background: linear-gradient(135deg, #4caf50 0%, #2e7d32 100%);
}

.credit-badge.good {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.credit-badge.normal {
  background: linear-gradient(135deg, #ff9800 0%, #f57c00 100%);
}

.credit-badge.bad {
  background: linear-gradient(135deg, #f44336 0%, #c62828 100%);
}

.member-details {
  margin-bottom: 20px;
}

.detail-row {
  display: flex;
  justify-content: space-between;
  padding: 8px 0;
  border-bottom: 1px solid #f0f0f0;
  font-size: 14px;
}

.detail-row:last-child {
  border-bottom: none;
}

.highlight-num {
  color: #667eea;
  font-weight: 600;
}

.danger-num {
  color: #f44336;
  font-weight: 600;
}

.member-stats {
  display: flex;
  gap: 20px;
  justify-content: space-around;
  padding: 15px;
  background: #f8f9fa;
  border-radius: 12px;
  margin-bottom: 15px;
}

.stat-item {
  text-align: center;
}

.stat-circle {
  width: 60px;
  height: 60px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  font-size: 20px;
  font-weight: bold;
  margin: 0 auto 8px;
}

.stat-item span {
  font-size: 13px;
  color: #666;
}

.member-records h5 {
  margin: 0 0 12px 0;
  color: #333;
  font-size: 14px;
}

.mini-records {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.mini-record {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 10px;
  background: white;
  border-radius: 8px;
  font-size: 13px;
}

.mini-icon {
  font-size: 16px;
}

.mini-text {
  flex: 1;
  color: #333;
}

.mini-date {
  color: #999;
}

.stats-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 20px;
  margin-bottom: 20px;
}

.stat-card.main-stat {
  grid-column: span 1;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  text-align: center;
}

.stat-card.main-stat h3 {
  color: white;
  margin: 10px 0;
}

.main-stat-icon {
  font-size: 48px;
  margin-bottom: 10px;
}

.progress-large {
  width: 100%;
  height: 12px;
  background: rgba(255, 255, 255, 0.3);
  border-radius: 6px;
  overflow: hidden;
  margin: 15px 0;
}

.progress-bar-large {
  height: 100%;
  background: white;
  border-radius: 6px;
  transition: width 0.3s ease;
}

.stat-value-large {
  font-size: 48px;
  font-weight: bold;
  margin: 10px 0;
}

.stat-desc {
  font-size: 14px;
  opacity: 0.9;
  margin: 0;
}

.stat-mini {
  font-size: 12px;
  color: #999;
  margin: 5px 0 0 0;
}

.course-stats-list {
  display: grid;
  gap: 20px;
}

.course-stat-item {
  background: #f8f9fa;
  border-radius: 12px;
  padding: 20px;
}

.course-stat-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
}

.course-stat-header h4 {
  margin: 0;
  color: #333;
  font-size: 16px;
}

.rate-badge {
  padding: 6px 16px;
  border-radius: 20px;
  font-size: 14px;
  font-weight: bold;
  color: white;
}

.rate-badge.excellent {
  background: linear-gradient(135deg, #4caf50 0%, #2e7d32 100%);
}

.rate-badge.good {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.rate-badge.normal {
  background: linear-gradient(135deg, #ff9800 0%, #f57c00 100%);
}

.rate-badge.low {
  background: linear-gradient(135deg, #f44336 0%, #c62828 100%);
}

.course-stat-info {
  display: flex;
  gap: 20px;
  margin-bottom: 15px;
  font-size: 14px;
  color: #666;
}

.rate-progress-container {
  width: 100%;
  height: 10px;
  background: #e0e0e0;
  border-radius: 5px;
  overflow: hidden;
  margin-bottom: 12px;
}

.rate-progress-bar {
  height: 100%;
  border-radius: 5px;
  transition: width 0.3s ease;
}

.rate-stats-row {
  display: flex;
  justify-content: space-between;
  font-size: 14px;
  color: #666;
}

.rate-stat strong {
  color: #333;
  margin-left: 4px;
}

.distribution-chart {
  display: flex;
  justify-content: space-around;
  align-items: flex-end;
  height: 200px;
  padding: 20px;
}

.dist-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 10px;
}

.dist-bar {
  width: 60px;
  border-radius: 8px 8px 0 0;
  transition: height 0.3s ease;
  min-height: 10px;
}

.dist-label {
  font-size: 13px;
  color: #666;
  font-weight: 500;
}

.dist-count {
  font-size: 18px;
  font-weight: bold;
  color: #333;
}

.btn-primary {
  padding: 12px 30px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  border: none;
  border-radius: 8px;
  font-size: 16px;
  cursor: pointer;
  align-self: flex-start;
}

.btn-sm {
  padding: 8px 16px;
  border: none;
  border-radius: 6px;
  cursor: pointer;
  font-size: 13px;
  background: #667eea;
  color: white;
}

.btn-success {
  background: #28a745;
}

.btn-danger {
  background: #dc3545;
}

.btn-sm:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.input-sm, .select-sm {
  padding: 6px 10px;
  border: 1px solid #ddd;
  border-radius: 4px;
  font-size: 13px;
}

.course-list, .booking-list, .member-list, .coach-list {
  display: grid;
  gap: 15px;
}

.course-item, .booking-item, .member-item, .coach-item {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  padding: 20px;
  background: #f8f9fa;
  border-radius: 12px;
  flex-wrap: wrap;
  gap: 15px;
}

.course-info h4, .booking-item h4, .member-item h4, .coach-item h4 {
  color: #333;
  margin-bottom: 10px;
}

.course-info p, .booking-item p, .member-item p, .coach-item p {
  color: #666;
  margin: 5px 0;
  font-size: 14px;
}

.course-actions, .booking-actions, .coach-actions {
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
  align-items: center;
}

.status {
  display: inline-block;
  padding: 4px 12px;
  border-radius: 20px;
  font-size: 12px;
  margin-top: 10px;
}

.status.SCHEDULED {
  background: #d4edda;
  color: #155724;
}

.status.COMPLETED {
  background: #cce5ff;
  color: #004085;
}

.status.CANCELLED {
  background: #f8d7da;
  color: #721c24;
}

.stats-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 20px;
}

.stat-card {
  background: white;
  border-radius: 16px;
  padding: 30px;
  text-align: center;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.1);
}

.stat-card h3 {
  color: #666;
  font-size: 16px;
  margin-bottom: 15px;
}

.stat-value {
  font-size: 36px;
  font-weight: bold;
  color: #667eea;
}
</style>

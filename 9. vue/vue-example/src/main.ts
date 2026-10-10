import { createApp } from 'vue'

// 从一个单文件组件中导入根组件
import UserList from '@/components/slot/emits/User.vue'

// 创建应用实例并挂载
createApp(UserList).mount('#app')

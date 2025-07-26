<template>
  <div style="margin: 30px 20px;width: 100%">
    <el-steps style="max-width: 600px" :active="active" finish-status="success" align-center>
      <el-step title="验证电子邮件" />
      <el-step title="重新设定密码" />
    </el-steps>
  </div>

  <transition name="el-fade-in-linear" mode="out-in">
    <div style="text-align: center;margin: 0 20px; height: 100%" v-if="active === 0">
      <div style="text-align: center; margin-top: 100px">
        <div style="font-size: 25px;font-weight: bold;">重置密码</div>
        <div style="font-size: 15px;color: gray;">请输入重置密码的电子邮件地址</div>
      </div>
      <div style="margin-top: 50px">
        <el-form :model="form" :rules="rules" @validate="onValidate" ref="formRef">
          <el-form-item prop="email">
            <el-input v-model="form.email" type="email" placeholder="电子邮件地址">
              <template #prefix>
                <el-icon><Message /></el-icon>
              </template>
            </el-input>
          </el-form-item>
          <el-form-item prop="code">
            <el-row :gutter="10" style="width: 100%">
              <el-col :span="18">
                <el-input v-model="form.code" type="text" placeholder="请输入验证码">
                  <template #prefix>
                    <el-icon><EditPen /></el-icon>
                  </template>
                </el-input>
              </el-col>
              <el-col :span="6" style="width: 100%">
                <el-button type="success" @click="validateEmail" :disabled="!isEmailValid || coldTime>0">
                  {{coldTime >0 ?  '请稍后' + coldTime + '秒' : '获取验证码' }}</el-button>
              </el-col>
            </el-row>
          </el-form-item>
        </el-form>
      </div>
      <div style="margin-top: 50px">
        <el-button style="width: 270px" type="danger" @click="startReset" plain>开始重置密码</el-button>
      </div>
    </div>
  </transition>
  <transition name="el-fade-in-linear" mode="out-in">
    <div style="text-align: center;margin: 0 20px;height: 100%" v-if="active === 1">
      <div style="text-align: center; margin-top: 100px">
        <div style="font-size: 25px;font-weight: bold;">重置密码</div>
        <div style="font-size: 15px;color: gray;">请输入您的新密码，务必牢记，防止丢失</div>
        <div style="margin-top: 50px">
          <el-form :model="form" :rules="rules" @validate="onValidate" ref="formRef">
            <el-form-item prop="password">
              <el-input v-model="form.password" type="password" placeholder="新密码">
                <template #prefix>
                  <el-icon><Lock/></el-icon>
                </template>
              </el-input>
            </el-form-item>
            <el-form-item prop="password_repeat">
              <el-input v-model="form.password_repeat" type="password" placeholder="重复新密码">
                <template #prefix>
                  <el-icon><Lock/></el-icon>
                </template>
              </el-input>
            </el-form-item>
          </el-form>
        </div>
        <div style="margin-top: 50px">
          <el-button style="width: 270px" type="danger" @click="doReset" plain>立即重置密码</el-button>
        </div>
      </div>
    </div>
  </transition>


</template>

<script setup>
import {reactive,ref} from "vue";
import {EditPen, Lock, Message} from "@element-plus/icons-vue";
import {post} from "@/net/index.js";
import {ElMessage} from "element-plus";
import router from "@/router/index.js";

const form = reactive({
  email: "",
  code : "",
  password: "",
  password_repeat: ""
});

const active = ref(0)
const isEmailValid = ref(false)
const formRef = ref()
const coldTime = ref(0)

const onValidate = (prop,isValid) => {
  if(prop === 'email')
    isEmailValid.value = isValid
}

const validatePassword= (rule, value, callback) => {
  if (value === '') {
    callback(new Error('请再次输入密码'))
  } else if (value !== form.password) {
    callback(new Error("两次输入的密码不一致"))
  } else {
    callback()
  }
}

const validateEmail = () => {
  post('/api/auth/valid-reset-email',{
    email: form.email
  },( message) => {
    ElMessage.success(message)
    isEmailValid.value = true
    coldTime.value = 30
    setInterval( () => coldTime.value--, 1000)
  })
}

const startReset = () => {
  formRef.value.validate((isValid) => {
    if(isValid) {
      post('/api/auth/start-reset',{
        email: form.email,
        code: form.code,
      },() => {
        active.value++
      })
    } else {
      ElMessage.warning('请填写电子邮件地址和验证码')
    }
  })
}

const doReset = () => {
  formRef.value.validate((isValid) => {
    if(isValid) {
      post('/api/auth/do-password',{
        password: form.password
      },() => {
        router.push('/')
      })
    } else {
      ElMessage.warning('请填写新的密码')
    }
  })
}


const rules = {
  password: [
    { required: true, message: '请输入密码', trigger: ['blur', 'change'] },
    { min: 6, max: 16, message: '密码长度必须在6-16个字符之间', trigger: ['blur', 'change'] }
  ],
  password_repeat: [
    { required: true, message: '请再次输入密码', trigger: ['blur', 'change'] },
    { validator: validatePassword, trigger: ['blur', 'change'] }
  ],
  email: [
    { required: true, message: '请输入电子邮件地址', trigger: ['blur', 'change'] },
    {type: 'email', message: '请输入合法的电子邮件地址', trigger: ['blur', 'change'] }
  ],
  code: [
    { required: true, message: '请输入验证码', trigger: ['blur', 'change'] },
    { min: 6, max: 6, message: '验证码长度必须为6个字符', trigger: ['blur', 'change'] }
  ]
}
</script>

<style scoped>

</style>
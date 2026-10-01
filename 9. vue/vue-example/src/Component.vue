<script setup lang="ts">
  import MyButton from "@/App.vue";
  let msg = "Hello Vue.js"

</script>

<template>
  <h1 class="greeting">Here is a child component</h1>
  <MyButton />
</template>

<style>
.greeting {
  color: green;
  font-weight: normal;
}
</style>
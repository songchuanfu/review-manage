<template>
	<view>
		<u-empty text="敬请期待" mode="message"  margin-top="300"></u-empty>
		<midButtonMenu></midButtonMenu>
		<tabBar :list="vuex_tabbar" :fixed="true" :placeholder="true" :mid-button="false" :safeAreaInsetBottom="true"
			:active-color="vuex_main_color" :inactive-color="vuex_defalut_color"></tabBar>
	</view>
</template>

<script>
	export default {
		data() {
			return {
				
			};
		}
	}
</script>

<style lang="scss">

</style>

<template>
    <view>
        <template>
            <view class="u-flex u-col-top">
                <view class="u-flex u-row-center circle-icon">
                    <view style="width: 50rpx;text-align: center">
                        {{data.abbreviation}}
                    </view>
                </view>
                <view class="u-flex u-col-top u-flex-11"
                      style="flex-direction: column; padding: 20rpx 15rpx 20rpx 0;">
                    <view class="u-flex u-row-between" style="width: 100%">
                        <view class="title-font u-flex-11">{{data.name}}</view>
                    </view>
                    <view class="u-flex u-row-between" style="width: 80%">
                        <view class="sub-title-font">{{data.company}}</view>
                        <view class="sub-title-end">{{data.post}}</view>
                    </view>
                </view>
            </view>
            <u-gap height="20" :bg-color="gapBgColor"></u-gap>
            <view class="u-flex u-col-top u-flex-11" style="flex-direction: column; padding: 17px 11px">
                <view class="u-flex">
                    <view class="u-p-r-16 sub-title-font">单位</view>
                    <view style="padding: 5px 0 0 10px;">{{data.company}}</view>
                </view>
            </view>
            <view style="padding-left: 11px">
                <u-line color="#E1E1E1" style="width: 95%;"></u-line>
            </view>
            <view class="u-flex u-col-top u-flex-11" style="flex-direction: column; padding: 17px 11px">
                <view class="u-flex">
                    <view class="u-p-r-16 sub-title-font">部门</view>
                    <view style="padding: 5px 0 0 10px;">{{data.department}}</view>
                </view>
            </view>
            <view style="padding-left: 11px">
                <u-line color="#E1E1E1" style="width: 95%;"></u-line>
            </view>
            <view class="u-flex u-col-top u-flex-11" style="flex-direction: column; padding: 17px 11px">
                <view class="u-flex">
                    <view class="u-p-r-16 sub-title-font">性别</view>
                    <view style="padding: 5px 0 0 10px;">{{data.sex}}</view>
                </view>
            </view>
            <view style="padding-left: 11px">
                <u-line color="#E1E1E1" style="width: 95%;"></u-line>
            </view>
            <view class="u-flex u-col-top u-flex-11" style="flex-direction: column; padding: 17px 11px">
              <view class="u-flex">
                <view class="u-p-r-16 sub-title-font">手机</view>
                <view class="u-flex u-flex-row u-row-between" style="width:600rpx">
                  <view style="padding: 5px 0 0 10px;">{{data.phoneNumber}}</view>
                  <u-icon name="phone" @click="callPhone(data.phoneNumber)"></u-icon>
                </view>
              </view>
            </view>
            <view style="padding-left: 11px">
                <u-line color="#E1E1E1" style="width: 95%;"></u-line>
            </view>
            <view class="u-flex u-col-top u-flex-11" style="flex-direction: column; padding: 17px 11px">
                <view class="u-flex">
                    <view class="u-p-r-16 sub-title-font">固话</view>
                  <view class="u-flex u-flex-row u-row-between" style="width:600rpx">
                    <view style="padding: 5px 0 0 10px;">{{data.outsideTel}}</view>
                    <u-icon name="phone" @click="callPhone(data.outsideTel)"></u-icon>
                  </view>
                </view>
            </view>
            <view style="padding-left: 11px">
                <u-line color="#E1E1E1" style="width: 95%;"></u-line>
            </view>
            <view class="u-flex u-col-top u-flex-11" style="flex-direction: column; padding: 17px 11px">
                <view class="u-flex">
                    <view class="u-p-r-16 sub-title-font">邮箱</view>
                    <view style="padding: 5px 0 0 10px;">{{data.mailbox}}</view>
                </view>
            </view>
            <view style="padding-left: 11px">
                <u-line color="#E1E1E1" style="width: 95%;"></u-line>
            </view>
        </template>
    </view>
</template>
<script>
    export default {
        data() {
            return {
                gapBgColor: "rgb(244, 244, 244)",
                todoList: [{id: 1}, {id: 2}, {id: 3}],
                data: {},
                name: "",
                orgId: ""
            };
        },
        onLoad(option) {
            if (option.orgId) {
                this.orgId = option.orgId
            }
            if (option.name) {
                this.name = option.name
            }
            this.getInformationDetail(option.id)
        },
        methods: {
            // 返回人员列表
            pageBack() {
                if (this.orgId) {
                    if (this.name) {
                        uni.navigateTo({
                            url: this.$setting.contextPath + 'pages/addressBook/informationList?orgId=' + this.orgId + '&name=' + this.name
                        });
                    } else {
                        uni.navigateTo({
                            url: this.$setting.contextPath + 'pages/addressBook/informationList?orgId=' + this.orgId
                        });
                    }
                } else {
                    uni.navigateTo({
                        url: this.$setting.contextPath + 'pages/addressBook/informationList?name=' + this.name
                    });
                }
            },
            getInformationDetail(id) {
                this.$u.api.addressBook.getInformationDetail(id).then(res => {
                    if (res.code == 0) {
                        // 简称截取名称后两位
                        res.data.name = res.data.name;
                        res.data.company = (res.data.company != null && res.data.company != "null") ? res.data.company : "无";
                        res.data.post = (res.data.post != null && res.data.post != "null") ? res.data.post : "无";
                        res.data.phoneNumber = (res.data.phoneNumber != null && res.data.phoneNumber != "null") ? res.data.phoneNumber : "无";
                        res.data.outsideTel = (res.data.outsideTel != null && res.data.outsideTel != "null") ? res.data.outsideTel : "无";
                        res.data.mailbox = (res.data.mailbox != null && res.data.mailbox != "null") ? res.data.mailbox : "无";
                        res.data.department = (res.data.department != null && res.data.department != "null") ? res.data.department : "无";
                        res.data.sex = (res.data.sex != null && res.data.sex != "null") ? res.data.sex : "未知";
                        res.data.abbreviation = (res.data.name.length > 2 ? res.data.name.substring(res.data.name.length - 2, res.data.name.length) : res.data.name)
                        this.data = res.data
                    }
                })
            },
            //调用拨号
            callPhone(phoneNumber){
                this.$u.deviceApi.phoneCall(phoneNumber);
            }
        }
    }
</script>

<style lang="scss">
    .circle-icon {
        width: 90rpx;
        height: 90rpx;
        margin: 22rpx 26rpx;
        font-size: 24rpx;
        font-family: PingFang SC;
        font-weight: 400;
        color: #FFFFFF;
        line-height: 30rpx;
        background-color: #13BFC2;
        border-radius: 18rpx;
    }

    .title-font {
        font-size: 38rpx;
        font-weight: 400;
        color: #000000;
        line-height: 40rpx;
    }

    .center-font {
        font-size: 38rpx;
        font-weight: 400;
        color: #999999;
        line-height: 40rpx;
    }

    .center-end {
        font-size: 38rpx;
        font-weight: 400;
        color: #333333;
        line-height: 40rpx;
    }

    .sub-title-font {
        margin-top: 6px;
        font-size: 30rpx;
        color: #999999;
        line-height: 46rpx;
        font-weight: 400;
    }

    .sub-title-end {
        font-size: 30rpx;
        color: #999999;
        line-height: 46rpx;
        font-weight: 400;
        margin-top: 6px;
    }

    .u-col-font {

    }
</style>

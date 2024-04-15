<!-- 按类型选择 -->
<template>
  <view class="user-org-container">
    <view class="header">
      <!-- 只能有一个根元素 -->
      <view class="sticky u-padding-20">
        <view class="u-p-20" style="background-color: #FFFFFF;">
          <scroll-view scroll-x="true" class="tree-scroll-view">
            <view class="u-flex u-flex-nowrap u-col-center">
              <block v-for="(item,index) in selectArr" :key="item.id">
                <view class="crumbs-item" :style="{color:index == selectArr.length-1?'#999':''}">
                  <text>{{item.name}}</text>
                </view>
                <u-icon name="arrow-right" v-show="!(index == selectArr.length-1)" color="#e1e1e1" size="28"></u-icon>
              </block>
            </view>
          </scroll-view>
        </view>
      </view>
    </view>
    <!-- </u-sticky> -->
    <view class="container">
      <view class="all u-p-20">
        <u-checkbox v-model="allRadio" shape="circle" @change="allCheckboxChange" :disabled="currentTree.length>0?false:true">全选</u-checkbox>
      </view>
      <u-gap height="20" bg-color="rgb(242, 242, 242)"></u-gap>
      <!-- 类型列表 -->
      <view class="department">
        <block v-for="(item,index) in currentTree" :key="item.id">
          <view class="u-flex u-col-center u-p-t-20 u-p-l-20 u-p-r-20">
            <u-checkbox v-model="item.check" shape="circle" @change="checkboxChange(item)" @click.stop></u-checkbox>
            <view class="u-border-bottom u-p-t-20  u-p-r-20 u-p-b-20" style="width: 100%;">
              <view class="" style="width: 70%;" @click="checkDepartment(index)">
                <text>{{item.name}}</text>
                <text style="color: #CCCCCC;">（{{item.count}}人）</text>
              </view>
            </view>
          </view>
        </block>
      </view>
    </view>
    <!-- 底部按钮 -->
    <view class="footer b-btn u-flex u-row-between u-p-20 u-border-top">
      <view class="u-line-1" style="color: #077FF6;">
        <text>已选择：</text>
        <text>{{seletcTxt}}</text>
      </view>
      <view>
        <u-button size="mini" :custom-style="confBtnCustomStyle" :hair-line="false" :disabled="chosenData.length>0?false:true" @click="confirm">确定</u-button>
        <u-button size="mini" :custom-style="{'margin-left':'20rpx'}" @click="cancel">取消</u-button>
      </view>
    </view>
  </view>
</template>
<script>
export default {
  data() {
    return {
      pid:'',
      roleName:'',
      keyword: '',
      allRadio: false,
      currentTree: [],
      selectArr: [{
        name: "选择网评员类型",
        index: -1,
        id: ""
      }],
      //最终选择结果
      chosenData: [],
      //存放被选人员
      chosenPerson:new Map(),
      //存放被选单位
      chosenCompany:[],
      seletcTxt: '',
      confBtnCustomStyle: {
        color: "#FFF",
        backgroundColor: "#077FF6",
        opacity: 0.4,
        margin: 0,
        border: 0
      },
      curIndex: 'company',
      clickIng: false
    };
  },
  created() {
    //this.init();
  },
  onShow() {
    //this.init();
  },
  methods: {
    init(obj){
      this.selectArr = [{
        name: "选择网评员类型",
        index: -1,
        id: ""
      }];
      this.currentTree = [];
      this.chosenData = [];
      this.seletcTxt = '';
      this.allRadio = false;
      this.clickIng = false;
      this.currentTree =[]
      this.groupByRemark().then(res=>{
        if(res.code==0)
          this.currentTree = res.data;
      })
    },
    groupByRemark(){
      return new Promise((resolve,reject)=>{
        //根据单位获取角色用户
        this.$u.api.task.groupByRemark().then(res=>{
          resolve(res);
        });
      })
    },
    //全选操作
    allCheckboxChange() {
      // 当前节点全选
      for (let i = 0; i < this.currentTree.length; i++) {
        this.currentTree[i].check = !this.allRadio;
      }
      this.currentChosenDataFun()
    },
    //单选事件
    checkboxChange(item) {
      item.check = !item.check;
      this.judgeCheckAll()
      this.currentChosenDataFun()
    },
    //选中单位
    checkDepartment(idx) {
      this.currentTree[idx].check = !this.currentTree[idx].check
      this.judgeCheckAll()
      this.currentChosenDataFun()
    },

    //判断是否全选
    judgeCheckAll() {
      let allBoolean = true
      this.currentTree.forEach(ct =>{
        if (!ct.check) {
          allBoolean = false
        }
      });
      this.allRadio = !this.currentTree.length ? false : allBoolean
    },

    //处理被选数据方法
    currentChosenDataFun() {
      let seletcTxtStr = ""
      let num = 0;
      let type = 0;
      let data = [];
      this.currentTree.forEach(el => {
        if(el.check){
          type ++;
          num += el.count;
          data.push(el)
        }
      });

      if(type > 0){
        seletcTxtStr = `${type}种类型，共${num}人`;
      }else{
        seletcTxtStr = ''
      }
      this.seletcTxt = seletcTxtStr
      this.chosenData =data;
      this.confBtnCustomStyle.opacity = data.length > 0 ? 1 : 0.4
    },

    //取消
    cancel(){
      this.$emit('cancel');
    },
    //确认
    confirm(){
      this.$emit('confirm',this.chosenData)
    }
  }
}
</script>

<style lang="scss" scoped>
.user-org-container {
  padding-bottom: 100rpx;
  height: 100%;
  width: 100%;
  overflow: hidden;
  background-color: #FFFFFF;
}
.close-box{
  position: fixed;
  top: 20rpx;
  right: 20rpx;
}
.sticky {
  background-color: #FFFFFF;
}
.all{
  background-color: #FFFFFF;
}
.header{
  height: 100rpx;
  /*padding-top: 20rpx;*/
}

.container{
  height: calc(100% - 100rpx);
  overflow: hidden;
}
.footer{
  height: 100rpx;
}

.department{
  height: calc(100% - 150rpx);
  overflow: auto;
  background-color: #FFFFFF;
}

.tree-scroll-view {
  height: 60rpx;
  width: 100%;

  .crumbs-item {
    // min-width: 100rpx;
    white-space: nowrap;
    padding: 10rpx;
    color: #077FF6;

    &:last-child {
      color: #999;
    }
  }
}



.personnel-item /deep/ .u-avatar,
.chosen-item /deep/ .u-avatar {
  color: #FFF;
  font-size: 28rpx !important;
}

.b-btn {
  width: 100%;
  height: 100rpx;
  // position: fixed;
  // bottom: 0;
  // left: 0;
  // z-index: 4;
  background-color: #FFFFFF;
}

.chosen-item {
  background-color: #FFFFFF;
}

.remove-class {
  color: #FF0000;
  font-size: 32rpx;
}
</style>

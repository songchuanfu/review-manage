<!-- 按单位选择 -->
<template>
  <view class="user-org-container">
    <view class="header">
      <!-- 只能有一个根元素 -->
      <view class="sticky u-padding-20">
        <view class="u-p-20" style="background-color: #FFFFFF;">
          <scroll-view scroll-x="true" scroll-y="true" class="tree-scroll-view">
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
        <scroll-view scroll-y="true" style="height: calc(100vh - 180rpx)">
          <view>
            <u-collapse :accordion="false" class="u-p-30">
              <u-collapse-item v-for="(item, index) in currentTree" :key="index" :disabled="false">
                <template slot="title">
                  <u-checkbox v-model="item.check" shape="circle" @change="checkboxChange(index,item)" @click.stop></u-checkbox>
                  <view class="u-border-bottom u-p-t-15 u-p-r-15 u-p-b-15" style="width: 100%;">
                    <view class="" style="width: 95%;" @click.stop="checkDepartment(index)">
                      <text>{{item.cName}}</text>
                      <text style="color: #CCCCCC;">（{{item.count}}人）</text>
                    </view>
                  </view>
                </template>
                <block v-for="(sub,idx) in item.children" :key="idx">
                  <view class="u-flex u-flex-row u-p-l-40">
                    <u-checkbox v-model="sub.check" shape="circle" @change="checkboxSubChange(index,idx,sub)" @click.stop></u-checkbox>
                    <view class="u-border-bottom u-p-t-10 u-p-r-10 u-p-b-10" style="width: 100%;">
                      <view class="" style="width: 70%;" @click.stop="checkSubType(index,idx)">
                        <text>{{sub.name}}</text>
                        <text style="color: #CCCCCC;">（{{sub.count}}人）</text>
                      </view>
                    </view>
                  </view>
                </block>
              </u-collapse-item>
            </u-collapse>
          </view>
        </scroll-view>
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
        name: "选择单位及类型",
        index: -1,
        id: ""
      }];
      this.currentTree = [];
      this.chosenData = [];
      this.seletcTxt = '';
      this.allRadio = false;
      this.clickIng = false;
      this.groupByCompany().then(res=>{
        if(res.code==0)
          this.currentTree = res.data;
          this.$forceUpdate();
      })
    },
    groupByCompany(){
      return new Promise((resolve,reject)=>{
        //根据单位获取角色用户
        this.$u.api.task.groupByCompany().then(res=>{
          resolve(res);
        });
      })
    },
    //全选操作
    allCheckboxChange() {
      // 当前节点全选
      for (let i = 0; i < this.currentTree.length; i++) {
        this.currentTree[i].check = !this.allRadio;
        this.currentTree[i].children.forEach(sub=>{
          sub.check = !this.allRadio;
        })
      }
      this.currentChosenDataFun()
    },
    //单选事件
    checkboxChange(idx,item) {
      item.check = !item.check;
      this.currentTree[idx].children.forEach(sub=>{
        sub.check = this.currentTree[idx].check;
      })
      this.judgeCheckAll()
      this.currentChosenDataFun()
    },
    //选中单位
    checkDepartment(idx) {
      this.currentTree[idx].check = !this.currentTree[idx].check;
      this.currentTree[idx].children.forEach(sub=>{
        sub.check = this.currentTree[idx].check;
      })
      this.judgeCheckAll()
      this.currentChosenDataFun()
    },

    //单选事件
    checkboxSubChange(idx,sidx,sub) {
      sub.check = !sub.check;
      let unChecked = 0;
      this.currentTree[idx].children.forEach(sub =>{
        if(!sub.check){
          unChecked ++;
        }
      })
      this.currentTree[idx].check = !(unChecked === this.currentTree[idx].children.length);
      this.judgeCheckAll()
      this.currentChosenDataFun()
    },

    //选中子类型
    checkSubType(idx,sidx){
      this.currentTree[idx].children[sidx].check = !this.currentTree[idx].children[sidx].check;
      let unChecked = 0;
      this.currentTree[idx].children.forEach(sub =>{
        if(!sub.check){
          unChecked ++;
        }
      })
      this.currentTree[idx].check = !(unChecked === this.currentTree[idx].children.length);
      this.judgeCheckAll();
      this.currentChosenDataFun();
    },

    //判断是否全选
    judgeCheckAll() {
      let allBoolean = true
      this.currentTree.forEach(ct =>{
        if (!ct.check) {
          allBoolean = false
        }else{
          ct.children.forEach(sub =>{
            if(!sub.check){
              allBoolean = false;
            }
          })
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
          data.push(el)
          el.children.forEach(sub => {
            if(sub.check){
              num += sub.count;
            }
          });
        }
      });

      if(type > 0){
        seletcTxtStr = `${type}个单位，共${num}人`;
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

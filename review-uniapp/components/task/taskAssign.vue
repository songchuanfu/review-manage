<template>
  <view class="user-org-container">
    <!-- <view class="close-box" @click="close">
      <u-icon name="close" size="40"></u-icon>
    </view> -->
    <!-- <u-sticky> -->
    <view class="header">
      <!-- 只能有一个根元素 -->
      <view class="sticky u-padding-20">
<!--        <view class="" >
          <u-search placeholder="搜索" v-model="keyword" @search="searchMember" @custom="searchMember"></u-search>
        </view>-->
        <view class="u-p-20" style="background-color: #FFFFFF;">
          <scroll-view scroll-x="true" class="tree-scroll-view">
            <view class="u-flex u-flex-nowrap u-col-center">
              <block v-for="(item,index) in selectArr" :key="item.id">
                <view class="crumbs-item" :style="{color:index == selectArr.length-1?'#999':''}" @click="index == selectArr.length-1?'':(!clickIng?perPagesCrumbs(index):'')">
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
<!--      <u-gap height="20" bg-color="rgb(242, 242, 242)"></u-gap>-->
      <view class="all u-p-20">
        <u-checkbox v-model="allRadio" shape="circle" @change="allCheckboxChange" :disabled="currentTree.length>0?false:true">全选</u-checkbox>
      </view>
      <u-gap height="20" bg-color="rgb(242, 242, 242)"></u-gap>
      <!-- 部门 -->
      <view class="department">
        <block v-for="(item,index) in currentTree" :key="item.id">
          <view class="u-flex u-col-center u-p-t-20 u-p-l-20 u-p-r-20" v-if="!item.hasOwnProperty('fullName')">
            <u-checkbox v-model="item.check" shape="circle" @change="checkboxChange" @click.stop></u-checkbox>
            <view class="u-flex u-row-between u-border-bottom u-p-t-20  u-p-r-20 u-p-b-20" style="width: 100%;">
              <view class="" style="width: 70%;" @click="checkDepartment(index)">
                <text>{{item.name}}</text>
                <text style="color: #CCCCCC;">（{{item.count}}人）</text>
              </view>
              <view class="u-flex" v-if="item.count > 0" :style="{color:!item.check?'#077FF6':'#ccc'}" @click="!clickIng?nextDepartment(index):''" @click.stop>
                <u-line color="#e1e1e1" length="30" direction="col" margin="0 20rpx" />
                <u-icon name="icon_subordinate" custom-prefix="custom-icon" :color="!item.check?'#077FF6':'#ccc'" size="38"></u-icon>
                <text class="u-m-l-10">下级</text>
              </view>
            </view>
          </view>
          <u-gap v-if="(currentTree.length>index+1)&&index&&item.hasOwnProperty('fullName')&&currentTree[index+1].hasOwnProperty('fullName')&&(!currentTree[index-1].hasOwnProperty('fullName'))" height="20" bg-color="rgb(242, 242, 242)"></u-gap>
          <!-- 人员 -->
          <view class="personnel" v-if="item.hasOwnProperty('fullName')">
            <view class="u-flex personnel-item u-p-20">
              <u-checkbox v-model="item.check" shape="circle" @change="checkboxChange"></u-checkbox>
              <u-avatar :text="item.fullName" mode="circle" bg-color="#077FF6" size="50"></u-avatar>
              <view class="u-flex u-row-between u-border-bottom u-p-t-10  u-p-r-10 u-p-b-10 u-m-l-20" style="width: 100%;" @click="checkDepartment(index)">
                <view class="">
                  <text>{{item.fullName}}</text>
                </view>
                <view class="u-font-24">
                  <text>{{item.companyName}}</text>
                </view>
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
        <text @click="isUPopup = true">{{seletcTxt}}</text>
      </view>
      <view>
        <u-button size="mini" :custom-style="confBtnCustomStyle" :hair-line="false" :disabled="chosenData.length>0?false:true" @click="confirm">确定</u-button>
        <u-button size="mini" :custom-style="{'margin-left':'20rpx'}" @click="cancel">取消</u-button>
      </view>
    </view>

    <!-- 已选择 -->
    <u-popup v-model="isUPopup" mode="right" :closeable="true" width="100%">
      <view class="" style="height: 100%;">
        <scroll-view scroll-y="true" class="u-p-t-46" style="height: 100%; box-sizing: border-box;">
          <view class="u-p-l-20 u-p-r-20">
            <block v-for="(item,index) in chosenData" :key="item.id">
              <view class="chosen-item u-p-t-20 u-p-b-20 u-border-bottom u-flex u-row-between">
                <view class="u-flex">
                  <block  v-if="item.fullName">
                    <view class="u-margin-right-10">
                      <u-avatar :text="item.fullName" mode="circle" bg-color="#077FF6" size="70"></u-avatar>
                    </view>
                    <view class="">
                      {{item.fullName}}
                    </view>
                  </block>
                  <block v-else>
                    <view class="u-margin-right-10">
                      <u-avatar :text="item.name" mode="circle" bg-color="#077FF6" size="70"></u-avatar>
                    </view>
                    <view class="">
                      {{item.name}}
                    </view>
                  </block>
                </view>
                <view class="remove-class u-p-10" @click="removeNode(item)">
                  移除
                </view>
              </view>
            </block>
          </view>
        </scroll-view>
      </view>
    </u-popup>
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
        name: "全部",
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
      isUPopup: false,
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
      if(obj){
        this.roleName = obj.roleName ? obj.roleName : '';
        this.pid = obj.pid ? obj.pid : '';
      }
      this.selectArr = [{
        name: "全部",
        index: -1,
        id: ""
      }];
      this.currentTree = [];
      this.chosenData = [];
      this.chosenCompany = [];
      this.chosenPerson = new Map();
      this.seletcTxt = '';
      this.allRadio = false;
      this.clickIng = false;
      this.loadTreeByPid().then(res=>{
        if(res.code==0)this.currentTree = res.data;
      })
    },
    loadTreeByPid(pid){
      pid = pid||this.pid;
      return new Promise((resolve,reject)=>{
        if(pid && pid !==''){
          //根据单位获取角色用户
          this.$u.api.task.findRoleUserList({orgId:pid,name:this.roleName}).then(res=>{
            this.curIndex = 'user';
            resolve(res);
          });
        }else{
          //获取角色下的单位列表
          this.$u.api.task.findRoleOrgList(this.roleName).then(res=>{
            this.curIndex = 'company';
            resolve(res);
          })
        }
      })
    },
    //全选操作
    allCheckboxChange() {
      // 当前节点全选
      for (let i = 0; i < this.currentTree.length; i++) {
        this.currentTree[i].check = this.allRadio;
      }
      this.currentChosenDataFun()
    },
    //单选事件
    checkboxChange(e) {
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
      let data = [];
      let levelNum = 0;
      const getData = (list) => {
        list.forEach(el => {
          //如果是第一层，则处理单位数据
          if (this.curIndex === 'company') {
            let idx = this.chosenCompany.findIndex(fel=>{
              return el.id === fel.id
            })
            if (el.check) {
              //不存在，则添加
              idx === -1 ?this.chosenCompany.push(el):'';
            }else{
              //已存在，则删除
              idx !== -1?this.chosenCompany.splice(idx,1):'';
            }
          }else {
            let personArr = this.chosenPerson.get(el.companyId);
            if(!personArr){
              personArr = [];
            }
            let idx = personArr.findIndex(fel=>{
              return el.id === fel.id
            });
            if (el.check) {
              //选中，且不存在，则添加
              idx === -1?personArr.push(el):"";
            } else {
              //未选中，且已存在，则删除
              idx !== -1? personArr.splice(idx,1):'';
            }
            if(personArr && personArr.length > 0){
              this.chosenPerson.set(el.companyId,personArr);
            }else{
              this.chosenPerson.delete(el.companyId);
            }
          }
        });
        //如果单位已被选，则对应的用户要清除
        this.chosenCompany.forEach(c=>{
          num = num+c.count;
          //++levelNum;
          data.push(c);
          //获取单位下的被选用户数组
          let personArr = this.chosenPerson.get(c.id);
          if(personArr && personArr.length > 0){
            //清除
            this.chosenPerson.delete(c.id);
          }
        });
        this.chosenPerson.forEach(m=>{
          m.forEach(p=>{
            num = num +1;
            data.push(p);
          })
        });
        if(num > 0){
          seletcTxtStr = levelNum>0?`${num}人,其中含有部门${levelNum}个`:`${num}人`;
        }else{
          seletcTxtStr = ''
        }
      }
      getData(this.currentTree)
      this.seletcTxt = seletcTxtStr
      this.chosenData =data;
      this.confBtnCustomStyle.opacity = data.length > 0 ? 1 : 0.4
    },
    // 点击下级
    nextDepartment(idx) {
      this.clickIng = true;
      if (this.currentTree[idx].check) return
      // 如果为一级节点则在导航上添加一个面包屑
      if (this.currentTree[idx].count > 0) {
        // 面包屑数据
        this.selectArr.push({
          name: this.currentTree[idx].name,
          index: idx,
          nextIdx: this.selectArr[this.selectArr.length - 1].index,
          id: this.currentTree[idx].id
        })
      }
      // 设置当前选中的数据
      this.loadTreeByPid(this.currentTree[idx].id).then(res=>{
        if(res.code==0)this.currentTree = res.data;
        this.setCurrentTreeCheck();
        this.judgeCheckAll();
        this.currentChosenDataFun();
        this.clickIng = false;
      })
    },

    // 面包屑往回点事件
    perPagesCrumbs(idx) {
      this.clickIng = true;
      this.loadTreeByPid(this.selectArr[idx].id).then(res=>{
        if(res.code==0)this.currentTree = res.data;
        this.selectArr.splice(idx + 1, (this.selectArr.length - idx))
        this.setCurrentTreeCheck();
        this.judgeCheckAll();
        this.currentChosenDataFun();
        this.clickIng = false;
      })
    },
    //设置当前被选中标记
    setCurrentTreeCheck(){
      this.currentTree.forEach(ct =>{
        if(this.curIndex === 'company'){
          //处理单位
          let idx = this.chosenCompany.findIndex(c=>{
            return ct.id === c.id;
          });
          if(idx !== -1){
            ct.check = true;
          }else{
            //判断当前机构下的人员被选数是否与总数相同
            let personArr = this.chosenPerson.get(ct.id);
            if(personArr && personArr.length === ct.count){
              ct.check = true;
            }else{
              ct.check = false;
            }
          }
        }else{
          //处理人员
          let personArr = this.chosenPerson.get(ct.companyId);
          if(personArr){
            let idx = personArr.findIndex(p =>{
              return ct.id === p.id;
            });
            if(idx !== -1){
              ct.check = true;
            }else{
              ct.check = false;
            }
          }
        }
      });
    },

    //移除已选择的数据
    removeNode(item) {
      if(item.fullName){
        //删除人员
        let personArr = this.chosenPerson.get(item.companyId);
        console.log(personArr);
        if(personArr){
          let idx = personArr.findIndex(p =>{
            return item.id === p.id;
          });
          if(idx !== -1){
            personArr.splice(idx,1);
          }
        }
      }else{
        //删除单位
        let idx = this.chosenCompany.findIndex(c =>{
          return item.id === c.id;
        });
        if(idx !== -1){
          this.chosenCompany.splice(idx,1);
        }
      }
      //删除被选中数据
      let idx = this.chosenData.findIndex(d => {
        return item.id === d.id;
      });
      if(idx !== -1){
        this.chosenData.splice(idx,1);
      }
      this.setCurrentTreeCheck();
      this.judgeCheckAll();
      this.currentChosenDataFun();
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

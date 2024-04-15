package com.yirong.review.exception;


import com.yirong.review.enumration.ErrorCodeEnum;

public class ErrorCodeException extends RuntimeException{
    private static final long serialVersionUID = -829943110142190748L;

    private ErrorCodeEnum errorCode;

    private int caseCode;

    private String resCode;

    public String getResCode() {
        return resCode;
    }

    public int getCaseCode(){
        return caseCode;
    }

    public ErrorCodeEnum getErrorCode(){
        return errorCode;
    }

    public ErrorCodeException(ErrorCodeEnum errorCode){
        super(errorCode.getMsg());
        this.errorCode = errorCode;
    }

    public ErrorCodeException(ErrorCodeEnum errorCode, Throwable throwable){
        super(throwable);
        this.errorCode = errorCode;
    }

    public ErrorCodeException(ErrorCodeEnum errorCode, String msg){
        super(msg);
        this.errorCode = errorCode;
    }

    public ErrorCodeException(String msg){
        super(msg);
        this.caseCode = 100;
        this.errorCode = ErrorCodeEnum.SYSTEM_PARAMETERS_EMPTY;
    }

    public ErrorCodeException(String msg, Throwable throwable){
        super(msg,throwable);
        this.caseCode = 100;
    }

    public ErrorCodeException(int caseCode, String msg){
        super(msg);
        this.caseCode = caseCode;
    }

    public ErrorCodeException(String resCode, String msg){
        super(msg);
        this.resCode = resCode;
    }
    @Override
    public String toString() {
        if(errorCode == null){
            return super.getMessage();
        }else{
            return this.errorCode.getCode() + " : " + this.errorCode.getMsg();
        }
    }
}

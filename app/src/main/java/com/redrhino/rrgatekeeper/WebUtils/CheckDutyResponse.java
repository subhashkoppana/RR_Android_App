package com.redrhino.rrgatekeeper.WebUtils;

public class CheckDutyResponse {
    private String message;

    private String auth_token;

    private String status;

    public String getMessage ()
    {
        return message;
    }

    public void setMessage (String message)
    {
        this.message = message;
    }

    public String getAuth_token ()
    {
        return auth_token;
    }

    public void setAuth_token (String auth_token)
    {
        this.auth_token = auth_token;
    }

    public String getStatus ()
    {
        return status;
    }

    public void setStatus (String status)
    {
        this.status = status;
    }

    @Override
    public String toString()
    {
        return "ClassPojo [message = "+message+", auth_token = "+auth_token+", status = "+status+"]";
    }
}

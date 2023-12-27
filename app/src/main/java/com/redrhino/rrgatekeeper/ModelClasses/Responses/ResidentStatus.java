package com.redrhino.rrgatekeeper.ModelClasses.Responses;

public class ResidentStatus {


    public ResidentStatus() {
    }
    private String message;

    private String show_resident_directory;

    private String status;

    public String getMessage ()
    {
        return message;
    }

    public void setMessage (String message)
    {
        this.message = message;
    }

    public String getShow_resident_directory ()
    {
        return show_resident_directory;
    }

    public void setShow_resident_directory (String show_resident_directory)
    {
        this.show_resident_directory = show_resident_directory;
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
        return "ClassPojo [message = "+message+", show_resident_directory = "+show_resident_directory+", status = "+status+"]";
    }
}

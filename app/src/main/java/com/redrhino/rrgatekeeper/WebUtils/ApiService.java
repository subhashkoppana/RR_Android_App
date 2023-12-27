package com.redrhino.rrgatekeeper.WebUtils;

import com.redrhino.rrgatekeeper.ModelClasses.Requests.GuestVisitorRequest;
import com.redrhino.rrgatekeeper.ModelClasses.Requests.LoginRequest;
import com.redrhino.rrgatekeeper.ModelClasses.Requests.PackageRequest;
import com.redrhino.rrgatekeeper.ModelClasses.Requests.RoasterCheckRequest;
import com.redrhino.rrgatekeeper.ModelClasses.Requests.ScanQrRequest;
import com.redrhino.rrgatekeeper.ModelClasses.Requests.ServiceAgentRequest;
import com.redrhino.rrgatekeeper.ModelClasses.Responses.AlertsResponse;
import com.redrhino.rrgatekeeper.ModelClasses.Responses.BlockslistResponse;
import com.redrhino.rrgatekeeper.ModelClasses.Responses.CheckInResponse;
import com.redrhino.rrgatekeeper.ModelClasses.Responses.DeliveryUpdateResponse;
import com.redrhino.rrgatekeeper.ModelClasses.Responses.EntryExitResponse;
import com.redrhino.rrgatekeeper.ModelClasses.Responses.LoginResponse;
import com.redrhino.rrgatekeeper.ModelClasses.Responses.ModelAccBy;
import com.redrhino.rrgatekeeper.ModelClasses.Responses.ModelChildSateyList;
import com.redrhino.rrgatekeeper.ModelClasses.Responses.ModelMaterialInList;
import com.redrhino.rrgatekeeper.ModelClasses.Responses.ModelMaterialOutList;
import com.redrhino.rrgatekeeper.ModelClasses.Responses.ModelPackageList;
import com.redrhino.rrgatekeeper.ModelClasses.Responses.ModelPropertyList;
import com.redrhino.rrgatekeeper.ModelClasses.Responses.ModelPropertyUserList;
import com.redrhino.rrgatekeeper.ModelClasses.Responses.ModelResidentList;
import com.redrhino.rrgatekeeper.ModelClasses.Responses.PropertiesResponse;
import com.redrhino.rrgatekeeper.ModelClasses.Responses.ResidentDirectoryResponse;
import com.redrhino.rrgatekeeper.ModelClasses.Responses.ResidentStatus;
import com.redrhino.rrgatekeeper.ModelClasses.Responses.ResidentsResponse;
import com.redrhino.rrgatekeeper.ModelClasses.Responses.ScanQRResponse;
import com.redrhino.rrgatekeeper.ModelClasses.Responses.SeekAuthorizationResponse;
import com.redrhino.rrgatekeeper.ModelClasses.Responses.UserProfileResponse;
import com.redrhino.rrgatekeeper.ModelClasses.Responses.VisitorsResponse;


import java.util.Map;

import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.Field;
import retrofit2.http.FormUrlEncoded;
import retrofit2.http.Multipart;
import retrofit2.http.POST;
import retrofit2.http.Part;
import retrofit2.http.PartMap;

public interface ApiService {

    int REQUEST_SUCCESS = 200;

    @POST("security_person_login")
    Call<LoginResponse> loginUser(@Body LoginRequest loginRequest);
    @FormUrlEncoded
    @POST("Security_person/site_settings")
    Call<ResidentStatus> resident_Status(@Field("site_id") String site_id);

    @FormUrlEncoded
    @POST("packages_list")
    Call<ModelPackageList> getPackageList(@Field("security_person_id") String security_person_id);

    @FormUrlEncoded
    @POST("security_child_safety_list")
    Call<ModelChildSateyList> getChildSafeteyList(@Field("site_id") String site_id,@Field("security_person_id") String security_person_id);

    @FormUrlEncoded
    @POST("property_users_list")
    Call<ModelPropertyUserList> getPropertyUserList(@Field("property_unit_id") String property_users_list,@Field("security_person_id") String security_person_id);

    @FormUrlEncoded
    @POST("deliver_package")
    Call<DeliveryUpdateResponse> deliverPackage(@Field("resident_package_id") String resident_package_id, @Field("user_id") String user_id, @Field("role_id") String role_id, @Field("security_person_id") String security_person_id);

    @FormUrlEncoded
    @POST("residents_list")
    Call<ModelResidentList> getResidentList(@Field("site_id") String site_id,@Field("property_unit_id") String property_unit_id,@Field("security_person_id") String security_person_id);

    @FormUrlEncoded
    @POST("properties_list")
    Call<ModelPropertyList> getPropertyList(@Field("site_id") String site_id, @Field("security_person_id") String security_person_id);

    @FormUrlEncoded
    @POST("domestic_help_list")
    Call<ModelAccBy> getAccList(@Field("property_unit_id") String property_unit_id,@Field("security_person_id") String security_person_id);

    @FormUrlEncoded
    @POST("seek_child_authentication")
    Call<ResponseBody> seekChildAuthentication(@Field("security_person_id") String security_person_id, @Field("resident_id") String resident_id,
                                                    @Field("location_name") String location_name, @Field("child_id") String child_id, @Field("property_unit_id") String property_unit_id, @Field("accompanied_with") String accompanied_with, @Field("description") String description, @Field("site_id") String site_id);

    @FormUrlEncoded
    @POST("material_out_requests")
    Call<ModelMaterialOutList> getMaterialOutList(@Field("site_id") String site_id,@Field("security_person_id") String security_person_id);

    @FormUrlEncoded
    @POST("material_in_requests")
    Call<ModelMaterialInList> getMaterialInList(@Field("site_id") String site_id, @Field("security_person_id") String security_person_id);

    @FormUrlEncoded
    @POST("update_material_out_request")
    Call<EntryExitResponse> closeTicket(@Field("request_id") String request_id,@Field("security_person_id") String security_person_id,@Field("edit_type")String edit_type);

    @FormUrlEncoded
    @POST("security_cancel_child_safety")
    Call<EntryExitResponse> cancelChildSafetyRequest(@Field("child_safety_id") String child_safety_id,@Field("security_person_id") String security_person_id);

    @FormUrlEncoded
    @POST("update_child_request")
    Call<EntryExitResponse> updateChildSafetyRequest(@Field("child_safety_id") String child_safety_id,@Field("security_person_id") String security_person_id);

    @FormUrlEncoded
    @POST("seek_authentication")
    Call<SeekAuthorizationResponse> seekAuthentication(@Field("invite_id") String invite_id, @Field("security_person_id") String security_person_id);

    @POST("add_package")
    Call<ResponseBody> addPackage(@Body PackageRequest packageRequest);

    @FormUrlEncoded
    @POST("security_person_logout")
    Call<ResponseBody> logout(@Field("security_person_id") String security_person_id);

    @FormUrlEncoded
    @POST("security_person_forgot_password")
    Call<ResponseBody> forgotpassword(@Field("email") String email);

    @FormUrlEncoded
    @POST("security_person_profile")
    Call<UserProfileResponse> person_profile(@Field("security_person_id") String security_person_id);

    @FormUrlEncoded
    @POST("security_person_change_password")
    Call<ResponseBody> change_password(@Field("security_person_id") String security_person_id, @Field("password") String password, @Field("old_password") String old_password);

    @POST("security_person_check_in")
    Call<CheckInResponse> check_roaster(@Body RoasterCheckRequest roasterCheckRequest);

    @FormUrlEncoded
    @POST("visitor_entry_and_exit")
    Call<EntryExitResponse> validatePasscode(@Field("security_person_id") String security_person_id, @Field("passcode") String passcode, @Field("flag") String flag);

/*

    @Multipart
    @POST("submit_visitor_details")
    Call<ResponseBody> submitVisitorDetails(@Part("visitor_id") String visitor_id
                , @Part("vehicle_number") String vehicle_number, @Part  MultipartBody.Part picture, @Part("security_person_id") String security_person_id);
*/


    @POST("submit_visitor_details")
    @Multipart
    Call<ResponseBody> submitVisitorDetails(@Part MultipartBody.Part image, @PartMap Map<String, RequestBody> map);

    @POST("scan_qr")
    Call<ScanQRResponse> scan_QR(@Body ScanQrRequest scanQrRequest);

    @FormUrlEncoded
    @POST("sec_resident_directory")
    Call<ResidentDirectoryResponse> sec_resident_directory(@Field("site_id") String site_id, @Field("security_person_id") String security_person_id);

    @FormUrlEncoded
    @POST("sec_blocks_list")
    Call<BlockslistResponse> sec_blocks_list(@Field("site_id") String site_id, @Field("security_person_id") String security_person_id);

    @FormUrlEncoded
    @POST("sec_property_units_list")
    Call<PropertiesResponse> sec_property_units_list(@Field("site_id") String site_id,@Field("block_department_id") String block_department_id, @Field("security_person_id") String security_person_id);

    @FormUrlEncoded
    @POST("residents_list")
    Call<ResidentsResponse> getResidents(@Field("site_id") String site_id,@Field("security_person_id") String security_person_id);

    @POST("guest_visitor_request")
    Call<ResponseBody> guestRequest(@Body GuestVisitorRequest guestVisitorRequest);

    @FormUrlEncoded
    @POST("properties_list")
    Call<PropertiesResponse> getProperties(@Field("site_id") String site_id,@Field("security_person_id") String security_person_id);

    @POST("service_agent_visitor_request")
    Call<ResponseBody> serviceAgentRequest(@Body ServiceAgentRequest serviceAgentRequest);

    @FormUrlEncoded
    @POST("visitor_list")
    Call<VisitorsResponse> visitor_list(@Field("security_person_id") String security_person_id, @Field("site_id") String site_id);

    @FormUrlEncoded
    @POST("all_visitor_list")
    Call<VisitorsResponse> all_visitor_list(@Field("security_person_id") String security_person_id, @Field("site_id") String site_id);

    @FormUrlEncoded
    @POST("alerts_list")
    Call<AlertsResponse> alerts_list(@Field("site_id") String site_id,@Field("security_person_id") String security_person_id);

    @FormUrlEncoded
    @POST("alert_status")
    Call<ResponseBody> alert_status(@Field("sos_id") String sos_id, @Field("status") String status, @Field("security_person_id") String security_person_id);

    @FormUrlEncoded
    @POST("exit")
    Call<ResponseBody> exitVisitor(@Field("security_person_id") String security_person_id, @Field("role") String role, @Field("entry_id") String entry_id,@Field("visitor_id") String visitor_id);

    @FormUrlEncoded
    @POST("check_visitor_status_security")
    Call<ResponseBody> checkVisitorStatus(@Field("visitor_id") String visitor_id);

    @FormUrlEncoded
    @POST("checkSecurityPersonInOut")
    Call<CheckDutyResponse> checkduty(@Field("security_person_id") String security_person_id);

}


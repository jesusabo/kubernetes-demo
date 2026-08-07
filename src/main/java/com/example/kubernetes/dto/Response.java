package com.example.kubernetes.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;

import java.util.Map;

@Getter
@Setter
public class Response {

    public String result;
    public String provider;
    public String documentation;
    public String terms_of_use;
    public int time_last_update_unix;
    public String time_last_update_utc;
    public int time_next_update_unix;
    public String time_next_update_utc;
    public int time_eol_unix;
    public String base_code;
    public Map<String, Double> rates;

}

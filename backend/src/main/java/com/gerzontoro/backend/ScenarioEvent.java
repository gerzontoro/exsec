package com.gerzontoro.backend;

import java.util.List;

public record ScenarioEvent(int number, String time, String title,
                            String situation, String question, List <Option> options){
    
    public record Option(String code, String text) {}
}
package com.example.love_prediction.controller;

import com.example.love_prediction.Response;
import com.example.love_prediction.dao.LoveRecord;
import com.example.love_prediction.dto.LoveRecordDTO;
import com.example.love_prediction.service.LoveRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class LoveRecordController {

    @Autowired
    private LoveRecordService loveRecordService;
    @GetMapping("/love_record/{id}")
    public Response<LoveRecordDTO> getLoveRecordById(@PathVariable long id){
        return Response.newSuccess(loveRecordService.getLoveRecordById(id));
    }

    @PostMapping("/love_record")
    public Response<Long> addNewLoveRecord(@RequestBody LoveRecordDTO loveRecordDTO){
        return Response.newSuccess(loveRecordService.addNewLoveRecord(loveRecordDTO));
    }

    @DeleteMapping("/love_record/{id}")
    public void deleteLoveRecordById(@PathVariable long id){
        loveRecordService.deleteLoveRecordById(id);
    }

    @PutMapping("/love_record/{id}")
    public Response<LoveRecordDTO> updateLoveRecordById(@PathVariable long id, @RequestParam(required = false)String personA,
                                                        @RequestParam(required = false) String personB){
        return Response.newSuccess(loveRecordService.updateLoveRecordById(id, personA, personB));
    }

    // 新增：根据 personA 和 personB 删除
    @DeleteMapping("/love_record")
    public void deleteLoveRecordByPersons(@RequestParam String personA,
                                          @RequestParam String personB) {
        loveRecordService.deleteLoveRecordByPersons(personA, personB);

    }
}

package com.truong.quanlykythi.service;

import com.truong.quanlykythi.dto.ThiSinhImportDTO;
import com.truong.quanlykythi.entity.CaThiPhongThi;
import com.truong.quanlykythi.entity.PhongThi;
import com.truong.quanlykythi.exception.BusinessException;
import com.truong.quanlykythi.repository.CaThiPhongThiRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class PhongThiAssignmentService {

    private final CaThiPhongThiRepository caThiPhongThiRepository;

    public PhongThiAssignmentService(CaThiPhongThiRepository caThiPhongThiRepository) {
        this.caThiPhongThiRepository = caThiPhongThiRepository;
    }

    public Map<PhongThi, List<ThiSinhImportDTO>> assignRooms(List<ThiSinhImportDTO> sortedStudents, Long caThiId) {
        List<CaThiPhongThi> ctpts = caThiPhongThiRepository.findByCaThiId(caThiId);
        if (ctpts.isEmpty()) {
            throw new BusinessException("Ca thi chưa được cấu hình phòng thi nào! Vui lòng cấu hình phòng thi trước.");
        }

        List<PhongThi> phongs = ctpts.stream().map(CaThiPhongThi::getPhongThi).collect(Collectors.toList());
        int tongSucChua = phongs.stream().mapToInt(PhongThi::getSucChua).sum();

        if (sortedStudents.size() > tongSucChua) {
            throw new BusinessException("Tổng sức chứa của các phòng (" + tongSucChua + ") không đủ cho " + sortedStudents.size() + " thí sinh!");
        }

        Map<PhongThi, List<ThiSinhImportDTO>> result = new LinkedHashMap<>();
        for (PhongThi p : phongs) {
            result.put(p, new ArrayList<>());
        }

        int currentRoomIdx = 0;
        int countInCurrentRoom = 0;
        
        for (ThiSinhImportDTO hs : sortedStudents) {
            PhongThi currentRoom = phongs.get(currentRoomIdx);
            
            // Nếu phòng hiện tại đã đầy, chuyển sang phòng tiếp theo
            if (countInCurrentRoom >= currentRoom.getSucChua()) {
                currentRoomIdx++;
                currentRoom = phongs.get(currentRoomIdx);
                countInCurrentRoom = 0;
            }

            result.get(currentRoom).add(hs);
            countInCurrentRoom++;
        }

        return result;
    }
}

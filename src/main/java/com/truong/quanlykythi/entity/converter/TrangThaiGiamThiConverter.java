package com.truong.quanlykythi.entity.converter;

import com.truong.quanlykythi.entity.PhanCongCoiThi.TrangThaiGiamThi;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class TrangThaiGiamThiConverter implements AttributeConverter<TrangThaiGiamThi, String> {

    @Override
    public String convertToDatabaseColumn(TrangThaiGiamThi attribute) {
        if (attribute == null) {
            return null;
        }
        return attribute.name();
    }

    @Override
    public TrangThaiGiamThi convertToEntityAttribute(String dbData) {
        if (dbData == null || dbData.trim().isEmpty()) {
            return TrangThaiGiamThi.CHUA_XAC_NHAN; // Default value for empty strings
        }
        try {
            return TrangThaiGiamThi.valueOf(dbData);
        } catch (IllegalArgumentException e) {
            return TrangThaiGiamThi.CHUA_XAC_NHAN; // Fallback
        }
    }
}
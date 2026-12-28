package spring.internship.dto;

import java.time.LocalDateTime;

import spring.internship.model.Meeting;

public record MeetingDto(Long id, LocalDateTime dateTime, String location, String notes) {

    public static MeetingDto from(Meeting m) {
        return new MeetingDto(m.getId(), m.getDateTime(), m.getLocation(), m.getNotes());
    }
}

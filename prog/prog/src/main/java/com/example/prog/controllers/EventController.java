package com.example.prog.controllers;

import com.example.prog.models.Event;
import com.example.prog.repositories.EventRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/events")
public class EventController {

    @Autowired
    private EventRepository eventRepository;

    // رابط لإضافة الفعاليات عبر Postman: http://localhost:8080/api/events/add
    @PostMapping("/add")
    public ResponseEntity<String> addEvent(@RequestBody Event event) {
        eventRepository.save(event);
        return ResponseEntity.ok("Event added successfully!");
    }

    // رابط جلب كل الفعاليات للأندرويد: http://localhost:8080/api/events/all
    @GetMapping("/all")
    public ResponseEntity<List<Event>> getAllEvents() {
        List<Event> events = eventRepository.findAll();
        return ResponseEntity.ok(events);
    }
    // رابط جديد لإضافة مصفوفة من الفعاليات دفعة واحدة
    @PostMapping(value = "/add-multiple", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<Event>> addMultipleEvents(@RequestBody List<Event> events) {
        List<Event> savedEvents = eventRepository.saveAll(events); // saveAll تحفظ القائمة كاملة فوراً
        return ResponseEntity.ok(savedEvents);
    }
}
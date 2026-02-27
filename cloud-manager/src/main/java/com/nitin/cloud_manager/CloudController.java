package com.nitin.cloud_manager;

import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.io.File;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@RestController
public class CloudController {

    private final String UPLOAD_DIR = System.getProperty("user.dir") + "/uploads/";

    public CloudController() {
        File directory = new File(UPLOAD_DIR);
        if (!directory.exists()) directory.mkdir();
    }

   
    @PostMapping("/upload")
    public String handleFileUpload(@RequestParam("file") MultipartFile file) {
        try {
            file.transferTo(new File(UPLOAD_DIR + file.getOriginalFilename()));
            return "File Uploaded Successfully!";
        } catch (IOException e) {
            return "Error: " + e.getMessage();
        }
    }

  
    @GetMapping("/files")
    public List<String> listFiles() {
        File directory = new File(UPLOAD_DIR);
        File[] files = directory.listFiles();
        if (files == null) return List.of();
        return Arrays.stream(files)
                .map(File::getName)
                .collect(Collectors.toList());
    }


    @GetMapping("/view/{filename}")
    public ResponseEntity<Resource> getFile(@PathVariable String filename) {
        File file = new File(UPLOAD_DIR + filename);
        if (!file.exists()) return ResponseEntity.notFound().build();
        
        Resource resource = new FileSystemResource(file);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + file.getName() + "\"")
                .body(resource);
    }
}
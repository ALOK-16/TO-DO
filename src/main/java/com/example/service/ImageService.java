package com.example.service;


import com.example.entity.Image;
import com.example.entity.Task;
import com.example.repo.ImageRepository;
import com.example.repo.TaskRepository;
import lombok.RequiredArgsConstructor;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;


@Service
@RequiredArgsConstructor
public class ImageService
{
    private final TaskRepository taskRepository;
    private final ImageRepository imageRepository;


    @Value("${file.upload-dir}")
    private  String uploadDirectory;


    public Image uploadImage(Long taskId,MultipartFile file)
    {
       Task task=taskRepository.findById(taskId).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Task not found"));
       if (file.isEmpty())
       {
           throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"File is empty");
       }

       try {

           File dir=new File(uploadDirectory);

           if (!dir.exists())
           {
               dir.mkdirs();
           }

          String fileName= UUID.randomUUID()+"_"+file.getOriginalFilename();
           Path path= Paths.get(uploadDirectory,fileName);
           Files.copy(file.getInputStream(),path, StandardCopyOption.REPLACE_EXISTING);
           String url= ServletUriComponentsBuilder
                   .fromCurrentContextPath()
                   .path("/files/")
                   .path(fileName)
                   .toUriString();

           Image img=new Image();
           img.setTask(task);
           img.setUrl(url);
           img.setOriginalName(file.getOriginalFilename());
           img.setContentType(file.getContentType());
           img.setSize(file.getSize());

           task.getImages().add(img);
            imageRepository.save(img);

            return  imageRepository.save(img);



       }catch (IOException e) {
           throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "File upload failed");
       }

    }

}
package com.example.javalearn.utils; /// utils package classes is for reusable helper function

import com.example.javalearn.models.Lesson;
import com.example.javalearn.models.LessonWrapper;
import com.example.javalearn.models.Section;
import com.google.gson.Gson; /// google library for converting json text and java objects

import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.util.List;

/// this class acts as the data bridge where converting or reading the json file (lessons.json)  from resources location and translate into it Java objects then use LessonDetailController can use to display lessons dynamically
public class LessonDataLoader {


    public static LessonWrapper loadLessons() { /// static means can be called like LessonDataLoader.loadLesson() without instantiating the class.
        /// inputStream used to read bytes from the files or resources
        /// InputStream reads bytes (stream of bytes is a sequence of data, with each byte consisting of 8 bits)
        ///  as it read the inputStream, it does not understand characters(like letters, symbols, etc.)
        InputStream inputStream = LessonDataLoader.class.getResourceAsStream("/data/lessons.json"); /// searching the file lessons.json

        /// error handling
        if (inputStream == null){ ///  check if the file is existing then if equal to null, it return null then print an error message
            System.err.println("❌ lessons.json file not found in /resources/data/");
            return null;
        }
        /// InputStreamReader bridges the inputStream into gson since gson needs characters (letters, symbols, etc.)
        /// it is like a translator that converts those bytes into readable text
        try(Reader reader = new InputStreamReader(inputStream)){ ///  reader is an abstract class for reading character data then the inputStreamReader is a bridge that converts bytes from an inputStream into character

            Gson gson = new Gson();
            /// this will convert json text to java object
            return gson.fromJson(reader, LessonWrapper.class); /// fromJson() reads json and turns it into a java objects then the toJson converts a java objects back to json
        }
        catch (Exception e){
            e.printStackTrace();
            return null;
        }
    }
    public static Lesson loadLessonById(int lessonId) {
        LessonWrapper wrapper = loadLessons();
        if(wrapper == null) return null;
        for(Section section : wrapper.getSections()) {
            for(Lesson lesson : section.getLessons()) {
                if(lesson.getId() == lessonId) return lesson;
            }
        }
        return null;
    }
    public static List<Lesson> loadLessonsInSection(Section section) {
        return section != null ? section.getLessons() : List.of();
    }

}

/// the json file are store physically disk as a series of bytes (binary data)
/// jvm doesn't know what those bytes mean (it just know it is a sequence of numbers) so use the InputStreamReader to convert it into readable text then
///  Gson file can convert translated json file into java objects. then,
///  pass it to LessonWrapper class

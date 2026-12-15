package com.example.file;

import org.springframework.http.HttpStatus;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.io.InputStream;
import java.util.Set;

public final class FileTypeDetector {

    private FileTypeDetector() {}

    public record Detected(String contentType, String ext) {}

    // only these may be displayed in the browser; everything else is download-only
    private static final Set<String> INLINE = Set.of(
            "image/jpeg", "image/png", "image/gif", "image/webp",
            "application/pdf",
            "audio/mpeg", "audio/wav", "audio/ogg", "audio/flac", "audio/mp4", "video/mp4");

    public static boolean isInline(String contentType) { return INLINE.contains(contentType); }

    public static Detected detect(MultipartFile f) {
        byte[] h = new byte[16];
        try (InputStream in = f.getInputStream()) {
            in.readNBytes(h, 0, 16);
        } catch (IOException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Could not read file");
        }
        int b0 = h[0] & 0xFF, b1 = h[1] & 0xFF, b2 = h[2] & 0xFF;

        if (b0 == 0xFF && b1 == 0xD8 && b2 == 0xFF) return new Detected("image/jpeg", ".jpg");
        if (b0 == 0x89 && at(h, 1, "PNG"))          return new Detected("image/png", ".png");
        if (at(h, 0, "GIF8"))                       return new Detected("image/gif", ".gif");
        if (at(h, 0, "RIFF") && at(h, 8, "WEBP"))   return new Detected("image/webp", ".webp");
        if (at(h, 0, "RIFF") && at(h, 8, "WAVE"))   return new Detected("audio/wav", ".wav");
        if (at(h, 0, "%PDF"))                       return new Detected("application/pdf", ".pdf");
        if (at(h, 0, "OggS"))                       return new Detected("audio/ogg", ".ogg");
        if (at(h, 0, "fLaC"))                       return new Detected("audio/flac", ".flac");
        if (at(h, 0, "ID3") || (b0 == 0xFF && (b1 & 0xE0) == 0xE0))
            return new Detected("audio/mpeg", ".mp3");
        if (at(h, 4, "ftyp")) {
            if (at(h, 8, "M4A ")) return new Detected("audio/mp4", ".m4a");
            if (at(h, 8, "isom") || at(h, 8, "mp42") || at(h, 8, "mp41") || at(h, 8, "avc1"))
                return new Detected("video/mp4", ".mp4");
        }
        // unknown type: stored, but always served as a download
        return new Detected("application/octet-stream", safeExt(f.getOriginalFilename()));
    }

    private static boolean at(byte[] h, int off, String s) {
        for (int i = 0; i < s.length(); i++) if (h[off + i] != (byte) s.charAt(i)) return false;
        return true;
    }

    private static String safeExt(String name) {
        if (name == null || !name.contains(".")) return "";
        String e = name.substring(name.lastIndexOf('.') + 1).toLowerCase().replaceAll("[^a-z0-9]", "");
        return e.isEmpty() || e.length() > 10 ? "" : "." + e;
    }
}

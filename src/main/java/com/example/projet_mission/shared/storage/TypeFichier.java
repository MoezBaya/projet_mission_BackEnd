package com.example.projet_mission.shared.storage;

/** Types de fichiers acceptés, reconnus par leur signature (jamais par le nom ou l'en-tête client). */
public enum TypeFichier {
    JPEG("jpg", "image/jpeg"),
    PNG("png", "image/png"),
    PDF("pdf", "application/pdf");

    private final String extension;
    private final String contentType;

    TypeFichier(String extension, String contentType) {
        this.extension = extension;
        this.contentType = contentType;
    }

    public String extension() { return extension; }

    public String contentType() { return contentType; }

    public boolean estImage() { return this != PDF; }

    /** Retourne le type d'après les premiers octets, ou null si le format n'est pas accepté. */
    public static TypeFichier detecter(byte[] c) {
        if (c == null || c.length < 5) return null;
        if ((c[0] & 0xFF) == 0xFF && (c[1] & 0xFF) == 0xD8 && (c[2] & 0xFF) == 0xFF) return JPEG;
        if ((c[0] & 0xFF) == 0x89 && c[1] == 'P' && c[2] == 'N' && c[3] == 'G') return PNG;
        if (c[0] == '%' && c[1] == 'P' && c[2] == 'D' && c[3] == 'F') return PDF;
        return null;
    }

    public static TypeFichier depuisExtension(String extension) {
        for (TypeFichier t : values()) {
            if (t.extension.equals(extension)) return t;
        }
        return null;
    }
}

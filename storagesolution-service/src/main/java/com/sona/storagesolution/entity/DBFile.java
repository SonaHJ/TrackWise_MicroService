package com.sona.storagesolution.entity;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "db_files")
public class DBFile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    private String type;

    @Lob
    @Column(name = "data", columnDefinition = "LONGBLOB")
    private byte[] data;

    @Column(name = "is_migrated_to_gcs", columnDefinition = "BOOLEAN DEFAULT FALSE")
    private Boolean isMigratedToGCS = false;

    @Column(name = "gcs_url")
    private String gcsUrl;

    @Column(name = "gcs_filename")
    private String gcsFilename;

    public DBFile() {}

    public DBFile(String name, String type, byte[] data) {
        this.name = name;
        this.type = type;
        this.data = data;
    }
}


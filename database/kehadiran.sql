-- UAS III: Modul Kehadiran. Jalankan SEKALI pada database db_sikursus.
USE db_sikursus;

CREATE TABLE IF NOT EXISTS kehadiran (
    id_kehadiran   INT AUTO_INCREMENT PRIMARY KEY,
    id_pendaftaran INT NOT NULL,
    pertemuan      INT NOT NULL,
    tanggal        DATE NOT NULL,
    status         ENUM('HADIR','IZIN','SAKIT','ALPA') NOT NULL DEFAULT 'HADIR',
    keterangan     VARCHAR(255) NULL,
    -- satu peserta hanya boleh diabsen sekali pada pertemuan yang sama
    UNIQUE KEY uk_kehadiran (id_pendaftaran, pertemuan),
    CONSTRAINT fk_kehadiran_pendaftaran
        FOREIGN KEY (id_pendaftaran) REFERENCES pendaftaran (id_pendaftaran)
        ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB;

package dev.masanting.rjaycarl.torrestrace;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import dev.masanting.rjaycarl.torrestrace.service.JpaStorageService;
import dev.masanting.rjaycarl.torrestrace.service.StorageService;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class TorresTraceApplicationTests {

    @Autowired
    private StorageService storageService;

    @Test
    void contextLoads() {
    }

    @Test
    void selectsJpaStorageWhenJpaIsAvailable() {
        assertThat(storageService).isInstanceOf(JpaStorageService.class);
    }

}

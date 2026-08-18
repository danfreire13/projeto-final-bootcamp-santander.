package dio.budgeting.infrastructure.web;

import dio.budgeting.infrastructure.ai.VoiceCommandService;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

/**
 * Ponto de entrada HTTP do fluxo de IA: o cliente envia um arquivo de audio
 * (ex.: "registre uma despesa de 50 reais com mercado") e recebe de volta
 * o texto transcrito, o texto de resposta e o audio (MP3) da resposta.
 */
@RestController
@RequestMapping("/api/voice-commands")
public class VoiceCommandController {

    private final VoiceCommandService voiceCommandService;

    public VoiceCommandController(VoiceCommandService voiceCommandService) {
        this.voiceCommandService = voiceCommandService;
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<byte[]> handleVoiceCommand(@RequestParam("audio") MultipartFile audio) throws IOException {
        var result = voiceCommandService.handle(new ByteArrayResource(audio.getBytes()) {
            @Override
            public String getFilename() {
                return audio.getOriginalFilename();
            }
        });

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType("audio/wav"))
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=resposta.wav")
                .header("X-Transcribed-Text", encodeHeader(result.transcribedText()))
                .header("X-Reply-Text", encodeHeader(result.replyText()))
                .body(result.audioReply());
    }

    // Cabecalhos HTTP nao aceitam acentos/caracteres especiais "crus";
    // aqui fazemos um encode simples para evitar erro em runtime.
    private String encodeHeader(String value) {
        return java.net.URLEncoder.encode(value, java.nio.charset.StandardCharsets.UTF_8);
    }
}

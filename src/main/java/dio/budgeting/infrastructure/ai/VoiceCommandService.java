package dio.budgeting.infrastructure.ai;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.openai.OpenAiAudioSpeechModel;
import org.springframework.ai.openai.OpenAiAudioTranscriptionModel;
import org.springframework.ai.openai.audio.speech.SpeechPrompt;
import org.springframework.ai.openai.audio.speech.SpeechResponse;
import org.springframework.ai.audio.transcription.AudioTranscriptionPrompt;
import org.springframework.ai.audio.transcription.AudioTranscriptionResponse;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;

/**
 * Orquestra o fluxo principal do desafio:
 *  1. Recebe o audio do cliente;
 *  2. Transcreve o audio em texto (TranscriptionModel);
 *  3. Manda o texto para o ChatClient, que decide qual @Tool chamar
 *     (BudgetingTools) para executar a intencao (criar/consultar transacao);
 *  4. Converte a resposta final em audio (TextToSpeechModel).
 */
@Service
public class VoiceCommandService {

    private static final String SYSTEM_PROMPT = """
            Voce e um assistente financeiro por voz. Interprete o comando do
            usuario e utilize as ferramentas disponiveis para registrar ou
            consultar transacoes financeiras. Responda sempre de forma curta,
            clara e em portugues, confirmando o que foi feito.
            """;

    private final OpenAiAudioTranscriptionModel transcriptionModel;
    private final OpenAiAudioSpeechModel speechModel;
    private final ChatClient chatClient;

    public VoiceCommandService(OpenAiAudioTranscriptionModel transcriptionModel,
                                OpenAiAudioSpeechModel speechModel,
                                ChatClient.Builder chatClientBuilder,
                                BudgetingTools budgetingTools) {
        this.transcriptionModel = transcriptionModel;
        this.speechModel = speechModel;
        this.chatClient = chatClientBuilder
                .defaultSystem(SYSTEM_PROMPT)
                .defaultTools(budgetingTools)
                .build();
    }

    /** Passo 2: audio -> texto. */
    public String transcribe(Resource audio) {
        AudioTranscriptionResponse response =
                transcriptionModel.call(new AudioTranscriptionPrompt(audio));
        return response.getResult().getOutput();
    }

    /** Passos 3 e 4: texto -> (tool calling) -> texto de resposta -> audio. */
    public VoiceCommandResult handleTranscribedCommand(String transcribedText) {
        String replyText = chatClient.prompt()
                .user(transcribedText)
                .call()
                .content();

        byte[] audioReply = textToSpeech(replyText);
        return new VoiceCommandResult(transcribedText, replyText, audioReply);
    }

    /** Fluxo completo: recebe audio, devolve texto + audio de resposta. */
    public VoiceCommandResult handle(Resource audio) {
        String transcribedText = transcribe(audio);
        return handleTranscribedCommand(transcribedText);
    }

    private byte[] textToSpeech(String text) {
        SpeechResponse response = speechModel.call(new SpeechPrompt(text));
        return response.getResult().getOutput();
    }

    public record VoiceCommandResult(String transcribedText, String replyText, byte[] audioReply) {
    }
}

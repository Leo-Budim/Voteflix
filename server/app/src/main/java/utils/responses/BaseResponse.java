package utils.responses;

public class BaseResponse {
    private final String status;
    private final String mensagem;

    public BaseResponse(String status, String mensagem) {
        this.status = status;
        this.mensagem = mensagem;
    }

    public String getStatus() {
        return status;
    }

    public String getMensagem() {
        return mensagem;
    }
}

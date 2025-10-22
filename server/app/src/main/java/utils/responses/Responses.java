package utils.responses;

public final class Responses {

    private Responses() {}

    public static final BaseResponse BAD_REQUEST = 
        new BaseResponse("400", "Erro: Operação não encontrada ou inválida");

    public static final BaseResponse UNAUTHORIZED = 
        new BaseResponse("401", "Falha interna do servidor");

    public static final BaseResponse FORBIDDEN = 
        new BaseResponse("403", "Erro: sem permissão");

    public static final BaseResponse NOT_FOUND = 
        new BaseResponse("404", "Erro: Recurso inexistente");

    public static final BaseResponse INVALID_INPUT = 
        new BaseResponse("405", "Erro: Campos inválidos, verifique o tipo e quantidade de caracteres");

    public static final BaseResponse ALREADY_EXISTIS = 
        new BaseResponse("409", "Erro: Recurso ja existe");

    public static final BaseResponse UNPROCESSABLE_ENTITY = 
        new BaseResponse("422", "Erro: Chaves faltantes ou invalidas");

    public static final BaseResponse INTERNAL_SERVER_ERROR = 
        new BaseResponse("500", "Erro: Falha interna do servidor");

    public static final BaseResponse CREATED = 
        new BaseResponse("201", "Sucesso: Recurso cadastrado");
}

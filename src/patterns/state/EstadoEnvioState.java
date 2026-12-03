package patterns.state;

import model.Envio;

public interface EstadoEnvioState {
    String getNombreEstado();
    void iniciarRuta(Envio envio) throws Exception;
    void confirmarEntrega(Envio envio) throws Exception;
    void registrarIntentoFallido(Envio envio) throws Exception;
    void solicitarReenvio(Envio envio) throws Exception;
    void habilitarRecogidaBodega(Envio envio, String infoBodega, String fecha) throws Exception;
    void entregarEnBodega(Envio envio, String adminNombre, String fecha) throws Exception;
}

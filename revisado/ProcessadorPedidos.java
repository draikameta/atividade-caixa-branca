import java.math.BigDecimal;
import java.math.RoundingMode;

/** Processa pedidos com validação explícita e arredondamento monetário. */
public class ProcessadorPedidos {
    private static final BigDecimal LIMITE_VIP = new BigDecimal("100");
    private static final BigDecimal FATOR_VIP = new BigDecimal("0.90");
    private static final BigDecimal TAXA_AVISTA = new BigDecimal("0.03");
    private static final BigDecimal TAXA_PARCELADO = new BigDecimal("0.08");
    private double ultimoTotal = 0;

    private static BigDecimal dinheiro(double valor) {
        if (!Double.isFinite(valor) || valor < 0) {
            throw new IllegalArgumentException("Valor monetário inválido");
        }
        return BigDecimal.valueOf(valor);
    }

    private static BigDecimal centavos(BigDecimal valor) {
        return valor.setScale(2, RoundingMode.HALF_UP);
    }

    private static double converter(BigDecimal valor) {
        double resultado = valor.doubleValue();
        if (!Double.isFinite(resultado)) {
            throw new IllegalArgumentException("Total fora do intervalo suportado");
        }
        return resultado;
    }

    /** Retorna a taxa em reais; entradas inválidas geram IllegalArgumentException. */
    public double calcularAcrescimo(String pagamento, double subtotal, int parcelas) {
        BigDecimal base = dinheiro(subtotal);
        if (parcelas < 1) {
            throw new IllegalArgumentException("Parcelas devem ser positivas");
        }
        if ("PIX".equals(pagamento)) {
            if (parcelas != 1) {
                throw new IllegalArgumentException("PIX deve ser à vista");
            }
            return 0;
        }
        if (!"CREDITO".equals(pagamento)) {
            throw new IllegalArgumentException("Forma de pagamento inválida");
        }
        BigDecimal taxa = parcelas > 1 ? TAXA_PARCELADO : TAXA_AVISTA;
        return converter(centavos(base.multiply(taxa)));
    }

    /** Retorna true em caso de sucesso; rejeita entradas inválidas com exceção. */
    public boolean processar(double[] precos, String pagamento, boolean vip, int parcelas) {
        // O resultado anterior não pode ser confundido com o pedido atual.
        ultimoTotal = 0;
        if (precos == null || precos.length == 0) {
            throw new IllegalArgumentException("Pedido deve conter itens");
        }
        BigDecimal subtotal = BigDecimal.ZERO;
        for (double preco : precos) {
            subtotal = subtotal.add(dinheiro(preco));
        }
        if (vip && subtotal.compareTo(LIMITE_VIP) > 0) {
            subtotal = subtotal.multiply(FATOR_VIP);
        }
        subtotal = centavos(subtotal);
        BigDecimal acrescimo = dinheiro(calcularAcrescimo(pagamento, converter(subtotal), parcelas));
        ultimoTotal = converter(centavos(subtotal.add(acrescimo)));
        return true;
    }

    public double getUltimoTotal() {
        return ultimoTotal;
    }
}

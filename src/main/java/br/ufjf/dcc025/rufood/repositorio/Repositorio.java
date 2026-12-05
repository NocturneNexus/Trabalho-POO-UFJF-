/* Estêvão Incerti Almeida - 202565027AC, João Marcos Lorrete Laviola - 202365035A, Lucas Cioletti - 202365103AB */
package br.ufjf.dcc025.rufood.repositorio;

import br.ufjf.dcc025.rufood.excecao.PersistenciaException;
import java.util.List;

public interface Repositorio<T> {
    void salvar(T entidade) throws PersistenciaException;
    void remover(String id) throws PersistenciaException;
    List<T> listarTodos() throws PersistenciaException;
    T buscarPorId(String id) throws PersistenciaException;
}
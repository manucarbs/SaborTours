package edu.sv.ues.dam235.sabortours.data.local;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.lifecycle.LiveData;

@Dao
public interface UsuarioDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void guardar(Usuario usuario);

    @Query("SELECT * FROM usuarios WHERE id = :id LIMIT 1")
    Usuario buscarPorId(String id);
    @Query("SELECT * FROM usuarios WHERE id = :id LIMIT 1")
    LiveData<Usuario> observar(String id);

    @Query("UPDATE usuarios SET nombre = :nombre, telefono = :telefono WHERE id = :id")
    void actualizarDatos(String id, String nombre, String telefono);

    @Query("UPDATE usuarios SET fotoUrl = :fotoUrl WHERE id = :id")
    void actualizarFoto(String id, String fotoUrl);

}
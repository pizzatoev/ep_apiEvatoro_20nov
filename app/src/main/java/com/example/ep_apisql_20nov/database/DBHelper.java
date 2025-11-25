package com.example.ep_apisql_20nov.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.example.ep_apisql_20nov.models.Empresa;

import java.util.ArrayList;
import java.util.List;

public class DBHelper extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "movildemoDB.db";
    private static final int DATABASE_VERSION = 1;

    // Tablas
    private static final String TABLE_EMPRESA = "Empresa";
    private static final String TABLE_SYNC_QUEUE = "sync_queue";


    // Columnas Empresa
    private static final String COL_EMPRESA_ID = "Id";
    private static final String COL_EMPRESA_NOMBRE = "Nombre";
    private static final String COL_EMPRESA_TELEFONOS = "Telefonos";
    private static final String COL_EMPRESA_DOMICILIO = "Domicilio";
    private static final String COL_EMPRESA_OBSERVACIONES = "Observaciones";
    private static final String COL_EMPRESA_CONTACTO = "Contacto";
    private static final String COL_EMPRESA_ABREVIATURA = "Abreviatura";

    // Columnas SyncQueue
    private static final String COL_SYNC_ID = "id";
    private static final String COL_SYNC_TABLE_NAME = "table_name";
    private static final String COL_SYNC_OPERATION = "operation";
    private static final String COL_SYNC_RECORD_ID = "record_id";
    private static final String COL_SYNC_JSON_DATA = "json_data";
    private static final String COL_SYNC_CREATED_AT = "created_at";


    public DBHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // Tabla Empresa
        String createEmpresaTable = "CREATE TABLE " + TABLE_EMPRESA + " (" +
                COL_EMPRESA_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_EMPRESA_NOMBRE + " TEXT NOT NULL, " +
                COL_EMPRESA_TELEFONOS + " TEXT, " +
                COL_EMPRESA_DOMICILIO + " TEXT, " +
                COL_EMPRESA_OBSERVACIONES + " TEXT, " +
                COL_EMPRESA_CONTACTO + " TEXT, " +
                COL_EMPRESA_ABREVIATURA + " TEXT" +
                ")";
        db.execSQL(createEmpresaTable);
        // Tabla SyncQueue
        String createSyncQueueTable = "CREATE TABLE " + TABLE_SYNC_QUEUE + " (" +
                COL_SYNC_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_SYNC_TABLE_NAME + " TEXT NOT NULL, " +
                COL_SYNC_OPERATION + " TEXT NOT NULL, " +
                COL_SYNC_RECORD_ID + " INTEGER, " +
                COL_SYNC_JSON_DATA + " TEXT, " +
                COL_SYNC_CREATED_AT + " TEXT DEFAULT CURRENT_TIMESTAMP" +
                ")";
        db.execSQL(createSyncQueueTable);

    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_EMPRESA);
        onCreate(db);
    }

    // ==================== MÉTODOS CRUD EMPRESA ====================

    public long insertarEmpresa(Empresa empresa) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        if (empresa.getIdEmpresa() != null) {
            values.put(COL_EMPRESA_ID, empresa.getIdEmpresa());
        }
        values.put(COL_EMPRESA_NOMBRE, empresa.getNombre());
        values.put(COL_EMPRESA_TELEFONOS, empresa.getTelefonos());
        values.put(COL_EMPRESA_DOMICILIO, empresa.getDomicilio());
        values.put(COL_EMPRESA_OBSERVACIONES, empresa.getObservaciones());
        values.put(COL_EMPRESA_CONTACTO, empresa.getContacto());
        values.put(COL_EMPRESA_ABREVIATURA, empresa.getAbreviatura());
        long id = db.insert(TABLE_EMPRESA, null, values);
        db.close();
        return id;
    }

    public boolean actualizarEmpresa(Empresa empresa) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_EMPRESA_NOMBRE, empresa.getNombre());
        values.put(COL_EMPRESA_TELEFONOS, empresa.getTelefonos());
        values.put(COL_EMPRESA_DOMICILIO, empresa.getDomicilio());
        values.put(COL_EMPRESA_OBSERVACIONES, empresa.getObservaciones());
        values.put(COL_EMPRESA_CONTACTO, empresa.getContacto());
        values.put(COL_EMPRESA_ABREVIATURA, empresa.getAbreviatura());
        int rowsAffected = db.update(TABLE_EMPRESA, values, COL_EMPRESA_ID + " = ?",
                new String[]{String.valueOf(empresa.getId())});
        db.close();
        return rowsAffected > 0;
    }

    public boolean eliminarEmpresa(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        int rowsAffected = db.delete(TABLE_EMPRESA, COL_EMPRESA_ID + " = ?",
                new String[]{String.valueOf(id)});
        db.close();
        return rowsAffected > 0;
    }

    public Empresa obtenerEmpresa(int id) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_EMPRESA, null, COL_EMPRESA_ID + " = ?",
                new String[]{String.valueOf(id)}, null, null, null);
        Empresa empresa = null;
        if (cursor.moveToFirst()) {
            empresa = cursorToEmpresa(cursor);
        }
        cursor.close();
        db.close();
        return empresa;
    }

    public List<Empresa> obtenerTodasEmpresas() {
        List<Empresa> empresas = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_EMPRESA, null, null, null, null, null, COL_EMPRESA_NOMBRE);
        if (cursor.moveToFirst()) {
            do {
                empresas.add(cursorToEmpresa(cursor));
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return empresas;
    }


    private Empresa cursorToEmpresa(Cursor cursor) {
        Empresa empresa = new Empresa();
        empresa.setIdEmpresa(cursor.getInt(cursor.getColumnIndexOrThrow(COL_EMPRESA_ID)));
        empresa.setNombre(cursor.getString(cursor.getColumnIndexOrThrow(COL_EMPRESA_NOMBRE)));
        empresa.setTelefonos(cursor.getString(cursor.getColumnIndexOrThrow(COL_EMPRESA_TELEFONOS)));
        empresa.setDomicilio(cursor.getString(cursor.getColumnIndexOrThrow(COL_EMPRESA_DOMICILIO)));
        empresa.setObservaciones(cursor.getString(cursor.getColumnIndexOrThrow(COL_EMPRESA_OBSERVACIONES)));
        empresa.setContacto(cursor.getString(cursor.getColumnIndexOrThrow(COL_EMPRESA_CONTACTO)));
        empresa.setAbreviatura(cursor.getString(cursor.getColumnIndexOrThrow(COL_EMPRESA_ABREVIATURA)));
        return empresa;
    }


    // ==================== MÉTODOS SYNC_QUEUE ====================

    public long agregarASyncQueue(String tableName, String operation, Integer recordId, String jsonData) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_SYNC_TABLE_NAME, tableName);
        values.put(COL_SYNC_OPERATION, operation);
        values.put(COL_SYNC_RECORD_ID, recordId);
        values.put(COL_SYNC_JSON_DATA, jsonData);
        long id = db.insert(TABLE_SYNC_QUEUE, null, values);
        db.close();
        return id;
    }

    public boolean eliminarSyncQueue(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        int rowsAffected = db.delete(TABLE_SYNC_QUEUE, COL_SYNC_ID + " = ?",
                new String[]{String.valueOf(id)});
        db.close();
        return rowsAffected > 0;
    }

    public List<SyncQueueItem> obtenerTodosSyncQueue() {
        List<SyncQueueItem> items = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_SYNC_QUEUE, null, null, null, null, null, COL_SYNC_CREATED_AT);
        if (cursor.moveToFirst()) {
            do {
                SyncQueueItem item = new SyncQueueItem();
                item.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COL_SYNC_ID)));
                item.setTableName(cursor.getString(cursor.getColumnIndexOrThrow(COL_SYNC_TABLE_NAME)));
                item.setOperation(cursor.getString(cursor.getColumnIndexOrThrow(COL_SYNC_OPERATION)));
                item.setRecordId(cursor.getInt(cursor.getColumnIndexOrThrow(COL_SYNC_RECORD_ID)));
                item.setJsonData(cursor.getString(cursor.getColumnIndexOrThrow(COL_SYNC_JSON_DATA)));
                item.setCreatedAt(cursor.getString(cursor.getColumnIndexOrThrow(COL_SYNC_CREATED_AT)));
                items.add(item);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return items;
    }

    // Clase auxiliar para SyncQueue
    public static class SyncQueueItem {
        private int id;
        private String tableName;
        private String operation;
        private Integer recordId;
        private String jsonData;
        private String createdAt;

        // Getters y Setters
        public int getId() { return id; }
        public void setId(int id) { this.id = id; }
        public String getTableName() { return tableName; }
        public void setTableName(String tableName) { this.tableName = tableName; }
        public String getOperation() { return operation; }
        public void setOperation(String operation) { this.operation = operation; }
        public Integer getRecordId() { return recordId; }
        public void setRecordId(Integer recordId) { this.recordId = recordId; }
        public String getJsonData() { return jsonData; }
        public void setJsonData(String jsonData) { this.jsonData = jsonData; }
        public String getCreatedAt() { return createdAt; }
        public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
    }
}


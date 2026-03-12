package com.ayesha.stockwise.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.ayesha.stockwise.models.Category;
import com.ayesha.stockwise.models.Product;
import com.ayesha.stockwise.models.StockTransaction;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "StockManagement.db";
    private static final int DATABASE_VERSION = 1;

    public static final String TABLE_CATEGORIES = "categories";
    public static final String TABLE_PRODUCTS = "products";
    public static final String TABLE_TRANSACTIONS = "stock_transactions";
    public static final String TABLE_USERS = "users";

    public static final String COL_ID = "id";
    public static final String COL_CREATED_AT = "created_at";

    public static final String COL_CAT_NAME = "name";
    public static final String COL_CAT_DESCRIPTION = "description";

    public static final String COL_PROD_NAME = "name";
    public static final String COL_PROD_SKU = "sku";
    public static final String COL_PROD_DESCRIPTION = "description";
    public static final String COL_PROD_CATEGORY_ID = "category_id";
    public static final String COL_PROD_PURCHASE_PRICE = "purchase_price";
    public static final String COL_PROD_SELLING_PRICE = "selling_price";
    public static final String COL_PROD_CURRENT_STOCK = "current_stock";
    public static final String COL_PROD_MINIMUM_STOCK = "minimum_stock";
    public static final String COL_PROD_UNIT = "unit";
    public static final String COL_PROD_IMAGE = "image_path";
    public static final String COL_PROD_UPDATED_AT = "updated_at";

    public static final String COL_TRANS_PRODUCT_ID = "product_id";
    public static final String COL_TRANS_TYPE = "transaction_type";
    public static final String COL_TRANS_QUANTITY = "quantity";
    public static final String COL_TRANS_PRICE = "price_per_unit";
    public static final String COL_TRANS_NOTES = "notes";
    public static final String COL_TRANS_DATE = "transaction_date";
    public static final String COL_TRANS_STOCK_BEFORE = "stock_before";
    public static final String COL_TRANS_STOCK_AFTER = "stock_after";

    public static final String COL_USER_USERNAME = "username";
    public static final String COL_USER_PASSWORD = "password";
    public static final String COL_USER_NAME = "full_name";
    public static final String COL_USER_ROLE = "role";

    private static DatabaseHelper instance;

    public static synchronized DatabaseHelper getInstance(Context context) {
        if (instance == null) {
            instance = new DatabaseHelper(context.getApplicationContext());
        }
        return instance;
    }

    private DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        db.setForeignKeyConstraintsEnabled(true);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {

        db.execSQL("CREATE TABLE " + TABLE_USERS + " (" +
                COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_USER_USERNAME + " TEXT UNIQUE NOT NULL, " +
                COL_USER_PASSWORD + " TEXT NOT NULL, " +
                COL_USER_NAME + " TEXT, " +
                COL_USER_ROLE + " TEXT DEFAULT 'staff', " +
                COL_CREATED_AT + " TEXT)");

        db.execSQL("CREATE TABLE " + TABLE_CATEGORIES + " (" +
                COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_CAT_NAME + " TEXT NOT NULL, " +
                COL_CAT_DESCRIPTION + " TEXT, " +
                COL_CREATED_AT + " TEXT)");

        db.execSQL("CREATE TABLE " + TABLE_PRODUCTS + " (" +
                COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_PROD_NAME + " TEXT NOT NULL, " +
                COL_PROD_SKU + " TEXT UNIQUE NOT NULL, " +
                COL_PROD_DESCRIPTION + " TEXT, " +
                COL_PROD_CATEGORY_ID + " INTEGER, " +
                COL_PROD_PURCHASE_PRICE + " REAL DEFAULT 0, " +
                COL_PROD_SELLING_PRICE + " REAL DEFAULT 0, " +
                COL_PROD_CURRENT_STOCK + " INTEGER DEFAULT 0, " +
                COL_PROD_MINIMUM_STOCK + " INTEGER DEFAULT 0, " +
                COL_PROD_UNIT + " TEXT DEFAULT 'pcs', " +
                COL_PROD_IMAGE + " TEXT, " +
                COL_CREATED_AT + " TEXT, " +
                COL_PROD_UPDATED_AT + " TEXT, " +
                "FOREIGN KEY(" + COL_PROD_CATEGORY_ID + ") REFERENCES " + TABLE_CATEGORIES + "(" + COL_ID + "))");

        db.execSQL("CREATE TABLE " + TABLE_TRANSACTIONS + " (" +
                COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_TRANS_PRODUCT_ID + " INTEGER, " +
                COL_TRANS_TYPE + " TEXT NOT NULL, " +
                COL_TRANS_QUANTITY + " INTEGER NOT NULL, " +
                COL_TRANS_PRICE + " REAL DEFAULT 0, " +
                COL_TRANS_NOTES + " TEXT, " +
                COL_TRANS_DATE + " TEXT, " +
                COL_TRANS_STOCK_BEFORE + " INTEGER, " +
                COL_TRANS_STOCK_AFTER + " INTEGER, " +
                "FOREIGN KEY(" + COL_TRANS_PRODUCT_ID + ") REFERENCES " + TABLE_PRODUCTS + "(" + COL_ID + "))");

        insertDefaultData(db);
    }

    private void insertDefaultData(SQLiteDatabase db) {

        String now = getCurrentDateTime();

        ContentValues user = new ContentValues();
        user.put(COL_USER_USERNAME, "admin");
        user.put(COL_USER_PASSWORD, "admin123");
        user.put(COL_USER_NAME, "Administrator");
        user.put(COL_USER_ROLE, "admin");
        user.put(COL_CREATED_AT, now);
        db.insert(TABLE_USERS, null, user);

        String[] categories = {"Electronics","Clothing","Food","Stationery","Tools"};

        for(String c : categories){
            ContentValues cat = new ContentValues();
            cat.put(COL_CAT_NAME,c);
            cat.put(COL_CREATED_AT,now);
            db.insert(TABLE_CATEGORIES,null,cat);
        }
    }

    @Override
    public void onUpgrade(SQLiteDatabase db,int oldVersion,int newVersion){

        db.execSQL("DROP TABLE IF EXISTS "+TABLE_TRANSACTIONS);
        db.execSQL("DROP TABLE IF EXISTS "+TABLE_PRODUCTS);
        db.execSQL("DROP TABLE IF EXISTS "+TABLE_CATEGORIES);
        db.execSQL("DROP TABLE IF EXISTS "+TABLE_USERS);

        onCreate(db);
    }

    private String getCurrentDateTime(){

        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
        return sdf.format(new Date());
    }

    // ================= USER =================



    // ================= CATEGORY =================

    public long addCategory(Category category){

        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(COL_CAT_NAME,category.getName());
        values.put(COL_CAT_DESCRIPTION,category.getDescription());
        values.put(COL_CREATED_AT,getCurrentDateTime());

        return db.insert(TABLE_CATEGORIES,null,values);
    }

    public List<Category> getAllCategories(){

        List<Category> categories = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        String query =
                "SELECT c.*, COUNT(p.id) as product_count " +
                        "FROM "+TABLE_CATEGORIES+" c " +
                        "LEFT JOIN "+TABLE_PRODUCTS+" p " +
                        "ON c.id=p.category_id " +
                        "GROUP BY c.id";

        Cursor cursor = db.rawQuery(query,null);

        if(cursor.moveToFirst()){

            do{

                Category cat = new Category();

                cat.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COL_ID)));
                cat.setName(cursor.getString(cursor.getColumnIndexOrThrow(COL_CAT_NAME)));
                cat.setDescription(cursor.getString(cursor.getColumnIndexOrThrow(COL_CAT_DESCRIPTION)));
                cat.setProductCount(cursor.getInt(cursor.getColumnIndexOrThrow("product_count")));

                categories.add(cat);

            }while(cursor.moveToNext());
        }

        cursor.close();
        return categories;
    }

    public boolean updateCategory(Category category) {

        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(COL_CAT_NAME, category.getName());
        values.put(COL_CAT_DESCRIPTION, category.getDescription());

        int rows = db.update(
                TABLE_CATEGORIES,
                values,
                COL_ID + "=?",
                new String[]{String.valueOf(category.getId())}
        );

        return rows > 0;
    }

    public boolean deleteCategory(int categoryId) {

        SQLiteDatabase db = this.getWritableDatabase();

        int rows = db.delete(
                TABLE_CATEGORIES,
                COL_ID + "=?",
                new String[]{String.valueOf(categoryId)}
        );

        return rows > 0;
    }

    public int getTotalCategories() {

        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_CATEGORIES, null);

        int count = 0;

        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }

        cursor.close();
        return count;
    }

    // ================= PRODUCTS =================

    public long addProduct(Product product){

        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();

        values.put(COL_PROD_NAME,product.getName());
        values.put(COL_PROD_SKU,product.getSku());
        values.put(COL_PROD_DESCRIPTION,product.getDescription());
        values.put(COL_PROD_CATEGORY_ID,product.getCategoryId());
        values.put(COL_PROD_PURCHASE_PRICE,product.getPurchasePrice());
        values.put(COL_PROD_SELLING_PRICE,product.getSellingPrice());
        values.put(COL_PROD_CURRENT_STOCK,product.getCurrentStock());
        values.put(COL_PROD_MINIMUM_STOCK,product.getMinimumStock());
        values.put(COL_PROD_UNIT,product.getUnit());
        values.put(COL_CREATED_AT,getCurrentDateTime());
        values.put(COL_PROD_UPDATED_AT,getCurrentDateTime());

        return db.insert(TABLE_PRODUCTS,null,values);
    }
    public boolean updateProduct(Product product) {

        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(COL_PROD_NAME, product.getName());
        values.put(COL_PROD_SKU, product.getSku());
        values.put(COL_PROD_DESCRIPTION, product.getDescription());
        values.put(COL_PROD_CATEGORY_ID, product.getCategoryId());
        values.put(COL_PROD_PURCHASE_PRICE, product.getPurchasePrice());
        values.put(COL_PROD_SELLING_PRICE, product.getSellingPrice());
        values.put(COL_PROD_CURRENT_STOCK, product.getCurrentStock());
        values.put(COL_PROD_MINIMUM_STOCK, product.getMinimumStock());
        values.put(COL_PROD_UNIT, product.getUnit());
        values.put(COL_PROD_UPDATED_AT, getCurrentDateTime());

        int rows = db.update(
                TABLE_PRODUCTS,
                values,
                COL_ID + "=?",
                new String[]{String.valueOf(product.getId())}
        );

        return rows > 0;
    }
    public List<Product> getAllProducts(){

        List<Product> products = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        String query =
                "SELECT p.*, c.name as category_name " +
                        "FROM "+TABLE_PRODUCTS+" p " +
                        "LEFT JOIN "+TABLE_CATEGORIES+" c " +
                        "ON p.category_id=c.id";

        Cursor cursor = db.rawQuery(query,null);

        if(cursor.moveToFirst()){

            do{

                products.add(cursorToProduct(cursor));

            }while(cursor.moveToNext());
        }

        cursor.close();
        return products;
    }

    private Product cursorToProduct(Cursor cursor){

        Product p = new Product();

        p.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COL_ID)));
        p.setName(cursor.getString(cursor.getColumnIndexOrThrow(COL_PROD_NAME)));
        p.setSku(cursor.getString(cursor.getColumnIndexOrThrow(COL_PROD_SKU)));
        p.setDescription(cursor.getString(cursor.getColumnIndexOrThrow(COL_PROD_DESCRIPTION)));
        p.setCategoryId(cursor.getInt(cursor.getColumnIndexOrThrow(COL_PROD_CATEGORY_ID)));
        p.setPurchasePrice(cursor.getDouble(cursor.getColumnIndexOrThrow(COL_PROD_PURCHASE_PRICE)));
        p.setSellingPrice(cursor.getDouble(cursor.getColumnIndexOrThrow(COL_PROD_SELLING_PRICE)));
        p.setCurrentStock(cursor.getInt(cursor.getColumnIndexOrThrow(COL_PROD_CURRENT_STOCK)));
        p.setMinimumStock(cursor.getInt(cursor.getColumnIndexOrThrow(COL_PROD_MINIMUM_STOCK)));
        p.setUnit(cursor.getString(cursor.getColumnIndexOrThrow(COL_PROD_UNIT)));

        try{
            p.setCategoryName(cursor.getString(cursor.getColumnIndexOrThrow("category_name")));
        }catch(Exception ignored){}

        return p;
    }

    public int getTotalProducts() {

        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_PRODUCTS, null);

        int count = 0;

        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }

        cursor.close();
        return count;
    }

    public Product getProductById(int id){

        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT * FROM "+TABLE_PRODUCTS+" WHERE id=?",
                new String[]{String.valueOf(id)});

        Product p = null;

        if(cursor.moveToFirst())
            p = cursorToProduct(cursor);

        cursor.close();

        return p;
    }

    public List<Product> searchProducts(String keyword) {

        List<Product> products = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        String query = "SELECT p.*, c.name AS category_name FROM " + TABLE_PRODUCTS + " p " +
                "LEFT JOIN " + TABLE_CATEGORIES + " c ON p.category_id = c.id " +
                "WHERE p.name LIKE ? OR p.sku LIKE ?";

        String search = "%" + keyword + "%";

        Cursor cursor = db.rawQuery(query, new String[]{search, search});

        if (cursor.moveToFirst()) {
            do {
                products.add(cursorToProduct(cursor));
            } while (cursor.moveToNext());
        }

        cursor.close();
        return products;
    }

    public boolean deleteProduct(int productId) {

        SQLiteDatabase db = this.getWritableDatabase();

        int rows = db.delete(
                TABLE_PRODUCTS,
                COL_ID + "=?",
                new String[]{String.valueOf(productId)}
        );

        return rows > 0;
    }

    public List<Product> getLowStockProducts() {
        List<Product> lowStockProducts = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        String query = "SELECT p.*, c.name AS category_name FROM " + TABLE_PRODUCTS + " p " +
                "LEFT JOIN " + TABLE_CATEGORIES + " c ON p.category_id = c.id " +
                "WHERE p." + COL_PROD_CURRENT_STOCK + " <= p." + COL_PROD_MINIMUM_STOCK;
        Cursor cursor = db.rawQuery(query, null);

        if (cursor.moveToFirst()) {
            do {
                lowStockProducts.add(cursorToProduct(cursor));
            } while (cursor.moveToNext());
        }

        cursor.close();
        return lowStockProducts;
    }

    // ================= TRANSACTIONS =================

    public long addTransaction(StockTransaction transaction){

        SQLiteDatabase db = this.getWritableDatabase();

        Product product = getProductById(transaction.getProductId());

        int stockBefore = product.getCurrentStock();
        int stockAfter;

        if(transaction.isStockIn())
            stockAfter = stockBefore + transaction.getQuantity();
        else
            stockAfter = stockBefore - transaction.getQuantity();

        ContentValues update = new ContentValues();
        update.put(COL_PROD_CURRENT_STOCK,stockAfter);
        update.put(COL_PROD_UPDATED_AT,getCurrentDateTime());

        db.update(TABLE_PRODUCTS,update,COL_ID+"=?",
                new String[]{String.valueOf(product.getId())});

        ContentValues values = new ContentValues();

        values.put(COL_TRANS_PRODUCT_ID,transaction.getProductId());
        values.put(COL_TRANS_TYPE,transaction.getTransactionType());
        values.put(COL_TRANS_QUANTITY,transaction.getQuantity());
        values.put(COL_TRANS_PRICE,transaction.getPricePerUnit());
        values.put(COL_TRANS_NOTES,transaction.getNotes());
        values.put(COL_TRANS_DATE,getCurrentDateTime());
        values.put(COL_TRANS_STOCK_BEFORE,stockBefore);
        values.put(COL_TRANS_STOCK_AFTER,stockAfter);

        return db.insert(TABLE_TRANSACTIONS,null,values);
    }

    public List<StockTransaction> getAllTransactions() {

        List<StockTransaction> transactions = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        // JOIN products to get product name, purchase_price, selling_price per transaction
        String query = "SELECT t.*, p.name AS product_name, p.sku AS product_sku, " +
                "p." + COL_PROD_PURCHASE_PRICE + " AS purchase_price, " +
                "p." + COL_PROD_SELLING_PRICE + " AS selling_price " +
                "FROM " + TABLE_TRANSACTIONS + " t " +
                "LEFT JOIN " + TABLE_PRODUCTS + " p ON t." + COL_TRANS_PRODUCT_ID + " = p." + COL_ID + " " +
                "ORDER BY t." + COL_TRANS_DATE + " DESC";

        Cursor cursor = db.rawQuery(query, null);

        if (cursor.moveToFirst()) {
            do {
                StockTransaction transaction = new StockTransaction();

                transaction.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COL_ID)));
                transaction.setProductId(cursor.getInt(cursor.getColumnIndexOrThrow(COL_TRANS_PRODUCT_ID)));
                transaction.setTransactionType(cursor.getString(cursor.getColumnIndexOrThrow(COL_TRANS_TYPE)));
                transaction.setQuantity(cursor.getInt(cursor.getColumnIndexOrThrow(COL_TRANS_QUANTITY)));
                transaction.setPricePerUnit(cursor.getDouble(cursor.getColumnIndexOrThrow(COL_TRANS_PRICE)));
                transaction.setNotes(cursor.getString(cursor.getColumnIndexOrThrow(COL_TRANS_NOTES)));
                transaction.setTransactionDate(cursor.getString(cursor.getColumnIndexOrThrow(COL_TRANS_DATE)));
                transaction.setStockBefore(cursor.getInt(cursor.getColumnIndexOrThrow(COL_TRANS_STOCK_BEFORE)));
                transaction.setStockAfter(cursor.getInt(cursor.getColumnIndexOrThrow(COL_TRANS_STOCK_AFTER)));

                // Product info from JOIN
                try { transaction.setProductName(cursor.getString(cursor.getColumnIndexOrThrow("product_name"))); } catch (Exception ignored) {}
                try { transaction.setProductSku(cursor.getString(cursor.getColumnIndexOrThrow("product_sku"))); } catch (Exception ignored) {}
                try { transaction.setPurchasePrice(cursor.getDouble(cursor.getColumnIndexOrThrow("purchase_price"))); } catch (Exception ignored) {}
                try { transaction.setSellingPrice(cursor.getDouble(cursor.getColumnIndexOrThrow("selling_price"))); } catch (Exception ignored) {}

                transactions.add(transaction);

            } while (cursor.moveToNext());
        }

        cursor.close();
        return transactions;
    }


    public int getLowStockCount() {

        SQLiteDatabase db = this.getReadableDatabase();

        String query = "SELECT COUNT(*) FROM " + TABLE_PRODUCTS +
                " WHERE " + COL_PROD_CURRENT_STOCK + " <= " + COL_PROD_MINIMUM_STOCK;

        Cursor cursor = db.rawQuery(query, null);

        int count = 0;

        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }

        cursor.close();
        return count;
    }

    public int getTotalTransactions() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_TRANSACTIONS, null);

        int count = 0;
        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }

        cursor.close();
        return count;
    }

    public double getTotalStockValue() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT SUM(" + COL_PROD_PURCHASE_PRICE + " * " + COL_PROD_CURRENT_STOCK + ") FROM " + TABLE_PRODUCTS,
                null
        );

        double totalValue = 0;
        if (cursor.moveToFirst()) {
            totalValue = cursor.getDouble(0);
        }

        cursor.close();
        return totalValue;
    }



}
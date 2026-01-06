package com.ashu.canteen.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.ashu.canteen.model.CartItem;
import com.ashu.canteen.model.FoodItem;
import com.ashu.canteen.model.Order;
import com.ashu.canteen.model.OrderItem;
import com.ashu.canteen.model.User;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "CanteenBite.db";
    private static final int DATABASE_VERSION = 1;
    private static final SimpleDateFormat DATE_FORMAT = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
    private static final Gson gson = new Gson();

    // Table Names
    private static final String TABLE_USERS = "users";
    private static final String TABLE_FOOD_ITEMS = "food_items";
    private static final String TABLE_CART_ITEMS = "cart_items";
    private static final String TABLE_ORDERS = "orders";

    // Common Column Names
    private static final String KEY_ID = "id";
    
    // Users Table Columns
    private static final String KEY_FULL_NAME = "full_name";
    private static final String KEY_EMAIL = "email";
    private static final String KEY_PHONE = "phone";
    private static final String KEY_ROLE = "role";
    private static final String KEY_IMAGE_URL = "image_url";
    
    // Food Items Table Columns
    private static final String KEY_NAME = "name";
    private static final String KEY_DESCRIPTION = "description";
    private static final String KEY_PRICE = "price";
    private static final String KEY_CATEGORY = "category";
    private static final String KEY_INGREDIENTS = "ingredients";
    private static final String KEY_IS_AVAILABLE = "is_available";
    private static final String KEY_RATING = "rating";
    private static final String KEY_PREPARATION_TIME = "preparation_time";
    
    // Cart Items Table Columns
    private static final String KEY_USER_ID = "user_id";
    private static final String KEY_FOOD_ITEM_ID = "food_item_id";
    private static final String KEY_QUANTITY = "quantity";
    private static final String KEY_SPECIAL_INSTRUCTIONS = "special_instructions";
    private static final String KEY_TIMESTAMP = "timestamp";
    
    // Orders Table Columns
    private static final String KEY_ITEMS = "items";
    private static final String KEY_TOTAL_AMOUNT = "total_amount";
    private static final String KEY_STATUS = "status";
    private static final String KEY_ORDER_TIME = "order_time";
    private static final String KEY_COMPLETION_TIME = "completion_time";
    private static final String KEY_PAYMENT_METHOD = "payment_method";
    private static final String KEY_IS_PAID = "is_paid";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // Create Users Table
        String CREATE_USERS_TABLE = "CREATE TABLE " + TABLE_USERS + "("
                + KEY_ID + " TEXT PRIMARY KEY,"
                + KEY_FULL_NAME + " TEXT,"
                + KEY_EMAIL + " TEXT,"
                + KEY_PHONE + " TEXT,"
                + KEY_ROLE + " TEXT,"
                + KEY_IMAGE_URL + " TEXT"
                + ")";
        
        // Create Food Items Table
        String CREATE_FOOD_ITEMS_TABLE = "CREATE TABLE " + TABLE_FOOD_ITEMS + "("
                + KEY_ID + " TEXT PRIMARY KEY,"
                + KEY_NAME + " TEXT,"
                + KEY_DESCRIPTION + " TEXT,"
                + KEY_PRICE + " REAL,"
                + KEY_IMAGE_URL + " TEXT,"
                + KEY_CATEGORY + " TEXT,"
                + KEY_INGREDIENTS + " TEXT,"
                + KEY_IS_AVAILABLE + " INTEGER,"
                + KEY_RATING + " REAL,"
                + KEY_PREPARATION_TIME + " INTEGER"
                + ")";
        
        // Create Cart Items Table
        String CREATE_CART_ITEMS_TABLE = "CREATE TABLE " + TABLE_CART_ITEMS + "("
                + KEY_ID + " TEXT PRIMARY KEY,"
                + KEY_USER_ID + " TEXT,"
                + KEY_FOOD_ITEM_ID + " TEXT,"
                + KEY_QUANTITY + " INTEGER,"
                + KEY_SPECIAL_INSTRUCTIONS + " TEXT,"
                + KEY_TIMESTAMP + " INTEGER,"
                + "FOREIGN KEY(" + KEY_USER_ID + ") REFERENCES " + TABLE_USERS + "(" + KEY_ID + "),"
                + "FOREIGN KEY(" + KEY_FOOD_ITEM_ID + ") REFERENCES " + TABLE_FOOD_ITEMS + "(" + KEY_ID + ")"
                + ")";
        
        // Create Orders Table
        String CREATE_ORDERS_TABLE = "CREATE TABLE " + TABLE_ORDERS + "("
                + KEY_ID + " TEXT PRIMARY KEY,"
                + KEY_USER_ID + " TEXT,"
                + KEY_ITEMS + " TEXT,"
                + KEY_TOTAL_AMOUNT + " REAL,"
                + KEY_STATUS + " TEXT,"
                + KEY_ORDER_TIME + " TEXT,"
                + KEY_COMPLETION_TIME + " TEXT,"
                + KEY_PAYMENT_METHOD + " TEXT,"
                + KEY_IS_PAID + " INTEGER,"
                + KEY_SPECIAL_INSTRUCTIONS + " TEXT,"
                + "FOREIGN KEY(" + KEY_USER_ID + ") REFERENCES " + TABLE_USERS + "(" + KEY_ID + ")"
                + ")";
        
        db.execSQL(CREATE_USERS_TABLE);
        db.execSQL(CREATE_FOOD_ITEMS_TABLE);
        db.execSQL(CREATE_CART_ITEMS_TABLE);
        db.execSQL(CREATE_ORDERS_TABLE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Drop older tables if existed
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_ORDERS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_CART_ITEMS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_FOOD_ITEMS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        
        // Create tables again
        onCreate(db);
    }
    
    // User CRUD Operations
    public long addUser(User user) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        
        values.put(KEY_ID, user.getId());
        values.put(KEY_FULL_NAME, user.getFullName());
        values.put(KEY_EMAIL, user.getEmail());
        values.put(KEY_PHONE, user.getPhone());
        values.put(KEY_ROLE, user.getRole());
        values.put(KEY_IMAGE_URL, user.getImageUrl());
        
        // Insert row
        long result = db.insert(TABLE_USERS, null, values);
        db.close();
        return result;
    }
    
    public User getUser(String userId) {
        SQLiteDatabase db = this.getReadableDatabase();
        
        Cursor cursor = db.query(TABLE_USERS,
                new String[]{KEY_ID, KEY_FULL_NAME, KEY_EMAIL, KEY_PHONE, KEY_ROLE, KEY_IMAGE_URL},
                KEY_ID + "=?",
                new String[]{userId},
                null, null, null, null);
        
        User user = null;
        if (cursor != null && cursor.moveToFirst()) {
            user = new User(
                    cursor.getString(cursor.getColumnIndex(KEY_ID)),
                    cursor.getString(cursor.getColumnIndex(KEY_FULL_NAME)),
                    cursor.getString(cursor.getColumnIndex(KEY_EMAIL)),
                    cursor.getString(cursor.getColumnIndex(KEY_PHONE)),
                    cursor.getString(cursor.getColumnIndex(KEY_ROLE)),
                    cursor.getString(cursor.getColumnIndex(KEY_IMAGE_URL))
            );
            cursor.close();
        }
        
        db.close();
        return user;
    }
    
    public List<User> getAllUsers() {
        List<User> users = new ArrayList<>();
        String selectQuery = "SELECT * FROM " + TABLE_USERS;
        
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(selectQuery, null);
        
        if (cursor.moveToFirst()) {
            do {
                User user = new User(
                        cursor.getString(cursor.getColumnIndex(KEY_ID)),
                        cursor.getString(cursor.getColumnIndex(KEY_FULL_NAME)),
                        cursor.getString(cursor.getColumnIndex(KEY_EMAIL)),
                        cursor.getString(cursor.getColumnIndex(KEY_PHONE)),
                        cursor.getString(cursor.getColumnIndex(KEY_ROLE)),
                        cursor.getString(cursor.getColumnIndex(KEY_IMAGE_URL))
                );
                users.add(user);
            } while (cursor.moveToNext());
        }
        
        cursor.close();
        db.close();
        return users;
    }
    
    public int updateUser(User user) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        
        values.put(KEY_FULL_NAME, user.getFullName());
        values.put(KEY_EMAIL, user.getEmail());
        values.put(KEY_PHONE, user.getPhone());
        values.put(KEY_ROLE, user.getRole());
        values.put(KEY_IMAGE_URL, user.getImageUrl());
        
        // Update row
        int rowsAffected = db.update(TABLE_USERS, values, KEY_ID + "=?",
                new String[]{user.getId()});
        db.close();
        return rowsAffected;
    }
    
    public void deleteUser(String userId) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_USERS, KEY_ID + "=?", new String[]{userId});
        db.close();
    }
    
    // Food Item CRUD Operations
    public long addFoodItem(FoodItem foodItem) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        
        // Generate a unique ID if not provided
        if (foodItem.getId() == null || foodItem.getId().isEmpty()) {
            foodItem.setId(UUID.randomUUID().toString());
        }
        
        values.put(KEY_ID, foodItem.getId());
        values.put(KEY_NAME, foodItem.getName());
        values.put(KEY_DESCRIPTION, foodItem.getDescription());
        values.put(KEY_PRICE, foodItem.getPrice());
        values.put(KEY_IMAGE_URL, foodItem.getImageUrl());
        values.put(KEY_CATEGORY, foodItem.getCategory());
        values.put(KEY_IS_AVAILABLE, foodItem.isAvailable() ? 1 : 0);
        values.put(KEY_RATING, foodItem.getRating());
        values.put(KEY_PREPARATION_TIME, foodItem.getPreparationTimeMinutes());
        
        // Convert ingredients list to JSON string
        if (foodItem.getIngredients() != null) {
            String ingredientsJson = gson.toJson(foodItem.getIngredients());
            values.put(KEY_INGREDIENTS, ingredientsJson);
        }
        
        // Insert row
        long result = db.insert(TABLE_FOOD_ITEMS, null, values);
        db.close();
        return result;
    }
    
    public FoodItem getFoodItem(String id) {
        SQLiteDatabase db = this.getReadableDatabase();
        
        Cursor cursor = db.query(TABLE_FOOD_ITEMS, null, KEY_ID + "=?",
                new String[]{id}, null, null, null, null);
        
        if (cursor != null && cursor.moveToFirst()) {
            FoodItem foodItem = new FoodItem(
                    cursor.getString(cursor.getColumnIndex(KEY_ID)),
                    cursor.getString(cursor.getColumnIndex(KEY_NAME)),
                    cursor.getString(cursor.getColumnIndex(KEY_DESCRIPTION)),
                    cursor.getDouble(cursor.getColumnIndex(KEY_PRICE)),
                    cursor.getString(cursor.getColumnIndex(KEY_IMAGE_URL)),
                    cursor.getString(cursor.getColumnIndex(KEY_CATEGORY))
            );
            
            foodItem.setAvailable(cursor.getInt(cursor.getColumnIndex(KEY_IS_AVAILABLE)) == 1);
            foodItem.setRating(cursor.getFloat(cursor.getColumnIndex(KEY_RATING)));
            foodItem.setPreparationTimeMinutes(cursor.getInt(cursor.getColumnIndex(KEY_PREPARATION_TIME)));
            
            // Parse ingredients JSON
            String ingredientsJson = cursor.getString(cursor.getColumnIndex(KEY_INGREDIENTS));
            if (ingredientsJson != null && !ingredientsJson.isEmpty()) {
                Type type = new TypeToken<List<String>>(){}.getType();
                List<String> ingredients = gson.fromJson(ingredientsJson, type);
                foodItem.setIngredients(ingredients);
            }
            
            cursor.close();
            return foodItem;
        }
        
        if (cursor != null) {
            cursor.close();
        }
        
        return null;
    }
    
    public List<FoodItem> getAllFoodItems() {
        List<FoodItem> foodItems = new ArrayList<>();
        
        String selectQuery = "SELECT * FROM " + TABLE_FOOD_ITEMS;
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(selectQuery, null);
        
        if (cursor.moveToFirst()) {
            do {
                FoodItem foodItem = new FoodItem(
                        cursor.getString(cursor.getColumnIndex(KEY_ID)),
                        cursor.getString(cursor.getColumnIndex(KEY_NAME)),
                        cursor.getString(cursor.getColumnIndex(KEY_DESCRIPTION)),
                        cursor.getDouble(cursor.getColumnIndex(KEY_PRICE)),
                        cursor.getString(cursor.getColumnIndex(KEY_IMAGE_URL)),
                        cursor.getString(cursor.getColumnIndex(KEY_CATEGORY))
                );
                
                foodItem.setAvailable(cursor.getInt(cursor.getColumnIndex(KEY_IS_AVAILABLE)) == 1);
                foodItem.setRating(cursor.getFloat(cursor.getColumnIndex(KEY_RATING)));
                foodItem.setPreparationTimeMinutes(cursor.getInt(cursor.getColumnIndex(KEY_PREPARATION_TIME)));
                
                // Parse ingredients JSON
                String ingredientsJson = cursor.getString(cursor.getColumnIndex(KEY_INGREDIENTS));
                if (ingredientsJson != null && !ingredientsJson.isEmpty()) {
                    Type type = new TypeToken<List<String>>(){}.getType();
                    List<String> ingredients = gson.fromJson(ingredientsJson, type);
                    foodItem.setIngredients(ingredients);
                }
                
                foodItems.add(foodItem);
            } while (cursor.moveToNext());
        }
        
        cursor.close();
        return foodItems;
    }
    
    public List<FoodItem> getFoodItemsByCategory(String category) {
        List<FoodItem> foodItems = new ArrayList<>();
        
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_FOOD_ITEMS, null, KEY_CATEGORY + "=?",
                new String[]{category}, null, null, null);
        
        if (cursor.moveToFirst()) {
            do {
                FoodItem foodItem = new FoodItem(
                        cursor.getString(cursor.getColumnIndex(KEY_ID)),
                        cursor.getString(cursor.getColumnIndex(KEY_NAME)),
                        cursor.getString(cursor.getColumnIndex(KEY_DESCRIPTION)),
                        cursor.getDouble(cursor.getColumnIndex(KEY_PRICE)),
                        cursor.getString(cursor.getColumnIndex(KEY_IMAGE_URL)),
                        cursor.getString(cursor.getColumnIndex(KEY_CATEGORY))
                );
                
                foodItem.setAvailable(cursor.getInt(cursor.getColumnIndex(KEY_IS_AVAILABLE)) == 1);
                foodItem.setRating(cursor.getFloat(cursor.getColumnIndex(KEY_RATING)));
                foodItem.setPreparationTimeMinutes(cursor.getInt(cursor.getColumnIndex(KEY_PREPARATION_TIME)));
                
                // Parse ingredients JSON
                String ingredientsJson = cursor.getString(cursor.getColumnIndex(KEY_INGREDIENTS));
                if (ingredientsJson != null && !ingredientsJson.isEmpty()) {
                    Type type = new TypeToken<List<String>>(){}.getType();
                    List<String> ingredients = gson.fromJson(ingredientsJson, type);
                    foodItem.setIngredients(ingredients);
                }
                
                foodItems.add(foodItem);
            } while (cursor.moveToNext());
        }
        
        cursor.close();
        return foodItems;
    }
    
    public int updateFoodItem(FoodItem foodItem) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        
        values.put(KEY_NAME, foodItem.getName());
        values.put(KEY_DESCRIPTION, foodItem.getDescription());
        values.put(KEY_PRICE, foodItem.getPrice());
        values.put(KEY_IMAGE_URL, foodItem.getImageUrl());
        values.put(KEY_CATEGORY, foodItem.getCategory());
        values.put(KEY_IS_AVAILABLE, foodItem.isAvailable() ? 1 : 0);
        values.put(KEY_RATING, foodItem.getRating());
        values.put(KEY_PREPARATION_TIME, foodItem.getPreparationTimeMinutes());
        
        // Convert ingredients list to JSON string
        if (foodItem.getIngredients() != null) {
            String ingredientsJson = gson.toJson(foodItem.getIngredients());
            values.put(KEY_INGREDIENTS, ingredientsJson);
        }
        
        // Update row
        return db.update(TABLE_FOOD_ITEMS, values, KEY_ID + "=?",
                new String[]{foodItem.getId()});
    }
    
    public void deleteFoodItem(String foodItemId) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_FOOD_ITEMS, KEY_ID + "=?", new String[]{foodItemId});
        db.close();
    }
    
    // Cart Item CRUD Operations
    public long addCartItem(CartItem cartItem) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        
        values.put(KEY_USER_ID, cartItem.getUserId());
        values.put(KEY_FOOD_ITEM_ID, cartItem.getFoodItemId());
        values.put(KEY_QUANTITY, cartItem.getQuantity());
        values.put(KEY_TIMESTAMP, cartItem.getTimestamp());
        
        // Insert row
        long result = db.insert(TABLE_CART_ITEMS, null, values);
        db.close();
        return result;
    }

    public CartItem getCartItem(String id) {
        SQLiteDatabase db = this.getReadableDatabase();
        
        String query = "SELECT c.*, f.* FROM " + TABLE_CART_ITEMS + " c "
                + "JOIN " + TABLE_FOOD_ITEMS + " f ON c." + KEY_FOOD_ITEM_ID + " = f." + KEY_ID
                + " WHERE c." + KEY_ID + " = ?";
        
        Cursor cursor = db.rawQuery(query, new String[]{id});
        
        if (cursor != null && cursor.moveToFirst()) {
            // Create FoodItem first
            FoodItem foodItem = new FoodItem(
                cursor.getString(cursor.getColumnIndex("f." + KEY_ID)),
                cursor.getString(cursor.getColumnIndex("f." + KEY_NAME)),
                cursor.getString(cursor.getColumnIndex("f." + KEY_DESCRIPTION)),
                cursor.getDouble(cursor.getColumnIndex("f." + KEY_PRICE)),
                cursor.getString(cursor.getColumnIndex("f." + KEY_IMAGE_URL)),
                cursor.getString(cursor.getColumnIndex("f." + KEY_CATEGORY))
            );
            
            // Create CartItem with FoodItem
            CartItem cartItem = new CartItem(
                cursor.getString(cursor.getColumnIndex("c." + KEY_USER_ID)),
                foodItem,
                cursor.getInt(cursor.getColumnIndex("c." + KEY_QUANTITY))
            );
            cartItem.setId(cursor.getString(cursor.getColumnIndex("c." + KEY_ID)));
            cartItem.setTimestamp(cursor.getLong(cursor.getColumnIndex("c." + KEY_TIMESTAMP)));
            
            cursor.close();
            return cartItem;
        }
        
        if (cursor != null) {
            cursor.close();
        }
        
        return null;
    }

    public List<CartItem> getCartItems(String userId) {
        List<CartItem> cartItems = new ArrayList<>();
        
        String query = "SELECT c.*, f.* FROM " + TABLE_CART_ITEMS + " c "
                + "JOIN " + TABLE_FOOD_ITEMS + " f ON c." + KEY_FOOD_ITEM_ID + " = f." + KEY_ID
                + " WHERE c." + KEY_USER_ID + " = ?";
        
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(query, new String[]{userId});
        
        if (cursor.moveToFirst()) {
            do {
                // Create FoodItem first
                FoodItem foodItem = new FoodItem(
                    cursor.getString(cursor.getColumnIndex("f." + KEY_ID)),
                    cursor.getString(cursor.getColumnIndex("f." + KEY_NAME)),
                    cursor.getString(cursor.getColumnIndex("f." + KEY_DESCRIPTION)),
                    cursor.getDouble(cursor.getColumnIndex("f." + KEY_PRICE)),
                    cursor.getString(cursor.getColumnIndex("f." + KEY_IMAGE_URL)),
                    cursor.getString(cursor.getColumnIndex("f." + KEY_CATEGORY))
                );
                
                // Create CartItem with FoodItem
                CartItem cartItem = new CartItem(
                    cursor.getString(cursor.getColumnIndex("c." + KEY_USER_ID)),
                    foodItem,
                    cursor.getInt(cursor.getColumnIndex("c." + KEY_QUANTITY))
                );
                cartItem.setId(cursor.getString(cursor.getColumnIndex("c." + KEY_ID)));
                cartItem.setTimestamp(cursor.getLong(cursor.getColumnIndex("c." + KEY_TIMESTAMP)));
                
                cartItems.add(cartItem);
            } while (cursor.moveToNext());
        }
        
        cursor.close();
        return cartItems;
    }

    public int updateCartItem(CartItem cartItem) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        
        values.put(KEY_USER_ID, cartItem.getUserId());
        values.put(KEY_FOOD_ITEM_ID, cartItem.getFoodItemId());
        values.put(KEY_QUANTITY, cartItem.getQuantity());
        values.put(KEY_TIMESTAMP, cartItem.getTimestamp());
        
        // Update row
        return db.update(TABLE_CART_ITEMS, values, KEY_ID + "=?",
                new String[]{cartItem.getId()});
    }

    public void deleteCartItem(String cartItemId) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_CART_ITEMS, KEY_ID + "=?", new String[]{cartItemId});
        db.close();
    }
    
    public void clearCart(String userId) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_CART_ITEMS, KEY_USER_ID + "=?", new String[]{userId});
        db.close();
    }

    // Order CRUD Operations
    public long addOrder(Order order) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        
        // Generate a unique ID if not provided
        if (order.getId() == null || order.getId().isEmpty()) {
            order.setId(UUID.randomUUID().toString());
        }
        
        values.put(KEY_ID, order.getId());
        values.put(KEY_USER_ID, order.getUserId());
        values.put(KEY_TOTAL_AMOUNT, order.getTotalAmount());
        values.put(KEY_STATUS, order.getStatus());
        values.put(KEY_PAYMENT_METHOD, order.getPaymentMethod());
        values.put(KEY_IS_PAID, order.isPaid() ? 1 : 0);
        values.put(KEY_SPECIAL_INSTRUCTIONS, order.getSpecialInstructions());
        
        // Convert order time to string
        if (order.getOrderTime() != null) {
            values.put(KEY_ORDER_TIME, DATE_FORMAT.format(order.getOrderTime()));
        }
        
        // Convert completion time to string
        if (order.getCompletionTime() != null) {
            values.put(KEY_COMPLETION_TIME, DATE_FORMAT.format(order.getCompletionTime()));
        }
        
        // Convert items list to JSON string
        if (order.getItems() != null) {
            String itemsJson = gson.toJson(order.getItems());
            values.put(KEY_ITEMS, itemsJson);
        }
        
        // Insert row
        long result = db.insert(TABLE_ORDERS, null, values);
        db.close();
        return result;
    }
    
    public Order getOrder(String id) {
        SQLiteDatabase db = this.getReadableDatabase();
        
        Cursor cursor = db.query(TABLE_ORDERS, null, KEY_ID + "=?",
                new String[]{id}, null, null, null, null);
        
        if (cursor != null && cursor.moveToFirst()) {
            Order order = new Order();
            order.setId(cursor.getString(cursor.getColumnIndex(KEY_ID)));
            order.setUserId(cursor.getString(cursor.getColumnIndex(KEY_USER_ID)));
            order.setTotalAmount(cursor.getDouble(cursor.getColumnIndex(KEY_TOTAL_AMOUNT)));
            order.setStatus(cursor.getString(cursor.getColumnIndex(KEY_STATUS)));
            order.setPaymentMethod(cursor.getString(cursor.getColumnIndex(KEY_PAYMENT_METHOD)));
            order.setPaid(cursor.getInt(cursor.getColumnIndex(KEY_IS_PAID)) == 1);
            order.setSpecialInstructions(cursor.getString(cursor.getColumnIndex(KEY_SPECIAL_INSTRUCTIONS)));
            
            // Parse order time
            String orderTimeStr = cursor.getString(cursor.getColumnIndex(KEY_ORDER_TIME));
            if (orderTimeStr != null && !orderTimeStr.isEmpty()) {
                try {
                    order.setOrderTime(DATE_FORMAT.parse(orderTimeStr));
                } catch (ParseException e) {
                    e.printStackTrace();
                }
            }
            
            // Parse completion time
            String completionTimeStr = cursor.getString(cursor.getColumnIndex(KEY_COMPLETION_TIME));
            if (completionTimeStr != null && !completionTimeStr.isEmpty()) {
                try {
                    order.setCompletionTime(DATE_FORMAT.parse(completionTimeStr));
                } catch (ParseException e) {
                    e.printStackTrace();
                }
            }
            
            // Parse items JSON
            String itemsJson = cursor.getString(cursor.getColumnIndex(KEY_ITEMS));
            if (itemsJson != null && !itemsJson.isEmpty()) {
                Type type = new TypeToken<List<CartItem>>(){}.getType();
                List<CartItem> items = gson.fromJson(itemsJson, type);
                order.setItems(items);
            }
            
            cursor.close();
            return order;
        }
        
        if (cursor != null) {
            cursor.close();
        }
        
        return null;
    }
    
    public List<Order> getOrdersByUser(String userId) {
        List<Order> orders = new ArrayList<>();
        
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_ORDERS, null, KEY_USER_ID + "=?",
                new String[]{userId}, null, null, KEY_ORDER_TIME + " DESC");
        
        if (cursor.moveToFirst()) {
            do {
                Order order = new Order();
                order.setId(cursor.getString(cursor.getColumnIndex(KEY_ID)));
                order.setUserId(cursor.getString(cursor.getColumnIndex(KEY_USER_ID)));
                order.setTotalAmount(cursor.getDouble(cursor.getColumnIndex(KEY_TOTAL_AMOUNT)));
                order.setStatus(cursor.getString(cursor.getColumnIndex(KEY_STATUS)));
                order.setPaymentMethod(cursor.getString(cursor.getColumnIndex(KEY_PAYMENT_METHOD)));
                order.setPaid(cursor.getInt(cursor.getColumnIndex(KEY_IS_PAID)) == 1);
                order.setSpecialInstructions(cursor.getString(cursor.getColumnIndex(KEY_SPECIAL_INSTRUCTIONS)));
                
                // Parse order time
                String orderTimeStr = cursor.getString(cursor.getColumnIndex(KEY_ORDER_TIME));
                if (orderTimeStr != null && !orderTimeStr.isEmpty()) {
                    try {
                        order.setOrderTime(DATE_FORMAT.parse(orderTimeStr));
                    } catch (ParseException e) {
                        e.printStackTrace();
                    }
                }
                
                // Parse completion time
                String completionTimeStr = cursor.getString(cursor.getColumnIndex(KEY_COMPLETION_TIME));
                if (completionTimeStr != null && !completionTimeStr.isEmpty()) {
                    try {
                        order.setCompletionTime(DATE_FORMAT.parse(completionTimeStr));
                    } catch (ParseException e) {
                        e.printStackTrace();
                    }
                }
                
                // Parse items JSON
                String itemsJson = cursor.getString(cursor.getColumnIndex(KEY_ITEMS));
                if (itemsJson != null && !itemsJson.isEmpty()) {
                    Type type = new TypeToken<List<CartItem>>(){}.getType();
                    List<CartItem> items = gson.fromJson(itemsJson, type);
                    order.setItems(items);
                }
                
                orders.add(order);
            } while (cursor.moveToNext());
        }
        
        cursor.close();
        return orders;
    }
    
    public int updateOrder(Order order) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        
        values.put(KEY_STATUS, order.getStatus());
        values.put(KEY_PAYMENT_METHOD, order.getPaymentMethod());
        values.put(KEY_IS_PAID, order.isPaid() ? 1 : 0);
        values.put(KEY_SPECIAL_INSTRUCTIONS, order.getSpecialInstructions());
        
        // Convert completion time to string
        if (order.getCompletionTime() != null) {
            values.put(KEY_COMPLETION_TIME, DATE_FORMAT.format(order.getCompletionTime()));
        }
        
        // Update row
        return db.update(TABLE_ORDERS, values, KEY_ID + "=?",
                new String[]{order.getId()});
    }
    
    public void deleteOrder(String orderId) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_ORDERS, KEY_ID + "=?", new String[]{orderId});
        db.close();
    }
} 
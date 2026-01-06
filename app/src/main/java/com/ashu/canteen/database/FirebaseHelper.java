package com.ashu.canteen.database;

import android.content.Context;
import android.content.SharedPreferences;
import android.net.Uri;
import android.util.Log;
import android.widget.Toast;

import androidx.annotation.NonNull;

import com.ashu.canteen.model.CartItem;
import com.ashu.canteen.model.Category;
import com.ashu.canteen.model.FoodItem;
import com.ashu.canteen.model.MenuItem;
import com.ashu.canteen.model.Order;
import com.ashu.canteen.model.User;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.android.gms.tasks.Tasks;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;
import com.google.firebase.storage.UploadTask;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class FirebaseHelper {
    private static final String TAG = "FirebaseHelper";

    // Firebase instances
    private FirebaseAuth mAuth;
    private FirebaseFirestore db;
    private FirebaseStorage storage;
    private FirebaseDatabase database;

    // Collection references
    private CollectionReference usersRef;
    private CollectionReference foodItemsRef;
    private CollectionReference cartItemsRef;
    private CollectionReference ordersRef;

    // Singleton instance
    private static FirebaseHelper instance;
    private static Context applicationContext;

    // Private constructor for singleton pattern
    private FirebaseHelper() {
        try {
            // Initialize Firebase Auth
            mAuth = FirebaseAuth.getInstance();
            if (mAuth == null) {
                throw new IllegalStateException("FirebaseAuth initialization failed");
            }

            // Initialize Firestore
            db = FirebaseFirestore.getInstance();
            if (db == null) {
                throw new IllegalStateException("FirebaseFirestore initialization failed");
            }

            // Initialize collections
            usersRef = db.collection("users");
            if (usersRef == null) {
                throw new IllegalStateException("Users collection reference initialization failed");
            }

            storage = FirebaseStorage.getInstance();
            database = FirebaseDatabase.getInstance();

            foodItemsRef = db.collection("food_items");
            cartItemsRef = db.collection("cart_items");
            ordersRef = db.collection("orders");

            Log.d(TAG, "FirebaseHelper initialized successfully");
        } catch (Exception e) {
            Log.e(TAG, "Firebase initialization failed: " + e.getMessage());
            if (applicationContext != null) {
                Toast.makeText(applicationContext, "Firebase initialization failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
            }
            throw new RuntimeException("Firebase initialization failed", e);
        }
    }

    // Get singleton instance
    public static synchronized FirebaseHelper getInstance(Context context) {
        if (instance == null) {
            applicationContext = context.getApplicationContext();
            instance = new FirebaseHelper();
        }
        return instance;
    }

    // Authentication methods
    public Task<AuthResult> registerUser(String email, String password) {
        return mAuth.createUserWithEmailAndPassword(email, password);
    }

    public Task<AuthResult> loginUser(String email, String password) {
        return mAuth.signInWithEmailAndPassword(email, password);
    }

    public void logoutUser() {
        try {
            if (mAuth != null) {
                mAuth.signOut();
            }
        } catch (Exception e) {
            Log.e(TAG, "Error logging out: " + e.getMessage());
        }
    }

    public FirebaseUser getCurrentUser() {
        try {
            if (mAuth == null) {
                Log.e(TAG, "FirebaseAuth is null");
                return null;
            }
            return mAuth.getCurrentUser();
        } catch (Exception e) {
            Log.e(TAG, "Error getting current user: " + e.getMessage());
            return null;
        }
    }

    // User CRUD operations
    public Task<Void> addUser(User user) {
        try {
            if (user == null || user.getId() == null) {
                throw new IllegalArgumentException("User or user ID cannot be null");
            }

            Map<String, Object> userMap = new HashMap<>();
            userMap.put("id", user.getId());
            userMap.put("fullName", user.getFullName());
            userMap.put("email", user.getEmail());
            userMap.put("phone", user.getPhone());
            userMap.put("role", user.getRole());
            userMap.put("imageUrl", user.getImageUrl());
            
            return usersRef.document(user.getId()).set(userMap);
        } catch (Exception e) {
            Log.e(TAG, "Error adding user: " + e.getMessage());
            return null;
        }
    }

    public Task<DocumentSnapshot> getUser(String userId) {
        try {
            if (usersRef == null) {
                Log.e(TAG, "Users collection reference is null");
                return null;
            }
            return usersRef.document(userId).get();
        } catch (Exception e) {
            Log.e(TAG, "Error getting user: " + e.getMessage());
            return null;
        }
    }

    public void getUserByEmail(String email, OnCompleteListener<QuerySnapshot> listener) {
        usersRef.whereEqualTo("email", email)
                .get()
                .addOnCompleteListener(listener);
    }

    public Task<Void> updateUser(User user) {
        Map<String, Object> userMap = new HashMap<>();
        userMap.put("fullName", user.getFullName());
        userMap.put("email", user.getEmail());
        userMap.put("phone", user.getPhone());
        userMap.put("role", user.getRole());
        userMap.put("imageUrl", user.getImageUrl());
        
        return usersRef.document(user.getId()).set(userMap);
    }

    public Task<Void> deleteUser(String userId) {
        return usersRef.document(userId).delete();
    }

    // Upload profile image
    public void uploadProfileImage(Uri imageUri, String userId, OnSuccessListener<Uri> successListener, OnFailureListener failureListener) {
        StorageReference storageRef = storage.getReference();
        StorageReference profileImagesRef = storageRef.child("profile_images/" + userId + ".jpg");

        profileImagesRef.putFile(imageUri)
                .addOnSuccessListener(taskSnapshot -> {
                    profileImagesRef.getDownloadUrl()
                            .addOnSuccessListener(successListener)
                            .addOnFailureListener(failureListener);
                })
                .addOnFailureListener(failureListener);
    }

    // Food Item CRUD operations
    public Task<DocumentReference> addFoodItem(FoodItem foodItem) {
        Map<String, Object> foodMap = new HashMap<>();
        foodMap.put("name", foodItem.getName());
        foodMap.put("description", foodItem.getDescription());
        foodMap.put("price", foodItem.getPrice());
        foodMap.put("imageUrl", foodItem.getImageUrl());
        foodMap.put("category", foodItem.getCategory());
        foodMap.put("isAvailable", foodItem.isAvailable());
        
        return foodItemsRef.add(foodMap);
    }

    public Task<DocumentSnapshot> getFoodItem(String foodItemId) {
        return foodItemsRef.document(foodItemId).get();
    }

    public Task<QuerySnapshot> getAllFoodItems() {
        return foodItemsRef.get();
    }

    public Task<QuerySnapshot> getFoodItemsByCategory(String category) {
        return foodItemsRef.whereEqualTo("category", category).get();
    }

    public Task<Void> updateFoodItem(FoodItem foodItem) {
        Map<String, Object> foodMap = new HashMap<>();
        foodMap.put("name", foodItem.getName());
        foodMap.put("description", foodItem.getDescription());
        foodMap.put("price", foodItem.getPrice());
        foodMap.put("imageUrl", foodItem.getImageUrl());
        foodMap.put("category", foodItem.getCategory());
        foodMap.put("isAvailable", foodItem.isAvailable());
        
        return foodItemsRef.document(foodItem.getId()).set(foodMap);
    }

    public Task<Void> deleteFoodItem(String foodItemId) {
        return foodItemsRef.document(foodItemId).delete();
    }

    // Upload food image
    public void uploadFoodImage(Uri imageUri, String foodItemId, OnSuccessListener<Uri> successListener, OnFailureListener failureListener) {
        StorageReference storageRef = storage.getReference();
        StorageReference foodImagesRef = storageRef.child("food_images/" + foodItemId + ".jpg");

        foodImagesRef.putFile(imageUri)
                .addOnSuccessListener(taskSnapshot -> {
                    foodImagesRef.getDownloadUrl()
                            .addOnSuccessListener(successListener)
                            .addOnFailureListener(failureListener);
                })
                .addOnFailureListener(failureListener);
    }

    // Cart Item CRUD operations
    public Task<DocumentReference> addCartItem(CartItem cartItem, String userId) {
        Map<String, Object> cartItemMap = new HashMap<>();
        cartItemMap.put("userId", userId);
        cartItemMap.put("foodItemId", cartItem.getFoodItemId());
        cartItemMap.put("name", cartItem.getName());
        cartItemMap.put("description", cartItem.getDescription());
        cartItemMap.put("price", cartItem.getPrice());
        cartItemMap.put("quantity", cartItem.getQuantity());
        cartItemMap.put("imageUrl", cartItem.getImageUrl());
        cartItemMap.put("category", cartItem.getCategory());
        cartItemMap.put("timestamp", cartItem.getTimestamp());

        return cartItemsRef.add(cartItemMap);
    }

    public Task<QuerySnapshot> getCartItems(String userId) {
        return cartItemsRef.whereEqualTo("userId", userId).get();
    }

    public Task<Void> updateCartItem(CartItem cartItem) {
        Map<String, Object> updates = new HashMap<>();
        updates.put("userId", cartItem.getUserId());
        updates.put("foodItemId", cartItem.getFoodItemId());
        updates.put("name", cartItem.getName());
        updates.put("description", cartItem.getDescription());
        updates.put("price", cartItem.getPrice());
        updates.put("quantity", cartItem.getQuantity());
        updates.put("imageUrl", cartItem.getImageUrl());
        updates.put("category", cartItem.getCategory());
        updates.put("timestamp", cartItem.getTimestamp());
        
        return cartItemsRef.document(cartItem.getId()).update(updates);
    }

    public Task<Void> deleteCartItem(String cartItemId) {
        return cartItemsRef.document(cartItemId).delete();
    }

    public Task<Void> clearCart(String userId) {
        return db.runTransaction(transaction -> {
            cartItemsRef.whereEqualTo("userId", userId)
                    .get()
                    .addOnCompleteListener(task -> {
                        if (task.isSuccessful()) {
                            for (QueryDocumentSnapshot document : task.getResult()) {
                                document.getReference().delete();
                            }
                        } else {
                            Log.d(TAG, "Error getting cart items: ", task.getException());
                        }
                    });
            return null;
        });
    }

    // Order CRUD operations
    public Task<DocumentReference> addOrder(Order order) {
        Map<String, Object> orderMap = new HashMap<>();
        orderMap.put("userId", order.getUserId());
        orderMap.put("items", order.getItems());
        orderMap.put("totalAmount", order.getTotalAmount());
        orderMap.put("status", order.getStatus());
        orderMap.put("orderTime", order.getOrderTime());
        orderMap.put("paymentMethod", order.getPaymentMethod());
        orderMap.put("isPaid", order.isPaid());
        orderMap.put("specialInstructions", order.getSpecialInstructions());

        return ordersRef.add(orderMap);
    }

    public Task<DocumentSnapshot> getOrder(String orderId) {
        return ordersRef.document(orderId).get();
    }

    public Task<QuerySnapshot> getOrdersByUser(String userId) {
        return ordersRef.whereEqualTo("userId", userId)
                .orderBy("orderTime", Query.Direction.DESCENDING)
                .limit(5)
                .get();
    }

    public Task<Void> updateOrder(Order order) {
        return ordersRef.document(order.getId()).set(order);
    }

    public Task<Void> deleteOrder(String orderId) {
        return ordersRef.document(orderId).delete();
    }

    public Task<Void> updateOrderStatus(String orderId, String status) {
        return ordersRef.document(orderId).update("status", status);
    }

    // Helper methods to convert DocumentSnapshot to model objects
    public User documentToUser(DocumentSnapshot document) {
        try {
            if (document != null && document.exists()) {
                User user = new User();
                user.setId(document.getString("id"));
                user.setFullName(document.getString("fullName"));
                user.setEmail(document.getString("email"));
                user.setPhone(document.getString("phone"));
                user.setRole(document.getString("role"));
                user.setImageUrl(document.getString("imageUrl"));
                return user;
            }
        } catch (Exception e) {
            Log.e(TAG, "Error converting document to user: " + e.getMessage());
        }
        return null;
    }

    public FoodItem documentToFoodItem(DocumentSnapshot document) {
        if (document.exists()) {
            FoodItem foodItem = document.toObject(FoodItem.class);
            foodItem.setId(document.getId());
            return foodItem;
        }
        return null;
    }

    public List<FoodItem> querySnapshotToFoodItems(QuerySnapshot querySnapshot) {
        List<FoodItem> foodItems = new ArrayList<>();
        for (QueryDocumentSnapshot document : querySnapshot) {
            FoodItem foodItem = document.toObject(FoodItem.class);
            foodItem.setId(document.getId());
            foodItems.add(foodItem);
        }
        return foodItems;
    }

    public Order documentToOrder(DocumentSnapshot document) {
        if (document.exists()) {
            Order order = document.toObject(Order.class);
            order.setId(document.getId());
            return order;
        }
        return null;
    }

    public List<Order> querySnapshotToOrders(QuerySnapshot querySnapshot) {
        List<Order> orders = new ArrayList<>();
        for (QueryDocumentSnapshot document : querySnapshot) {
            Order order = document.toObject(Order.class);
            order.setId(document.getId());
            orders.add(order);
        }
        return orders;
    }

    // Category methods
    public Task<QuerySnapshot> getAllCategories() {
        return db.collection("categories").get();
    }

    public Task<DocumentReference> addCategory(Category category) {
        Map<String, Object> categoryMap = new HashMap<>();
        categoryMap.put("name", category.getName());
        categoryMap.put("imageUrl", category.getImageUrl());
        
        return db.collection("categories").add(categoryMap);
    }

    public Task<Void> updateCategory(Category category) {
        Map<String, Object> categoryMap = new HashMap<>();
        categoryMap.put("name", category.getName());
        categoryMap.put("imageUrl", category.getImageUrl());
        
        return db.collection("categories").document(category.getId()).set(categoryMap);
    }

    public Task<Void> deleteCategory(String categoryId) {
        return db.collection("categories").document(categoryId).delete();
    }

    public Task<QuerySnapshot> getCategoriesByType(String type) {
        return db.collection("categories")
                .whereEqualTo("type", type)
                .orderBy("name")
                .get();
    }

    public Task<QuerySnapshot> getPopularFoodItems() {
        return db.collection("foods")
                .whereEqualTo("isPopular", true)
                .orderBy("name")
                .limit(10)
                .get();
    }

    public Task<List<MenuItem>> getMenuItems() {
        return db.collection("menu_items")
                .get()
                .continueWith(task -> {
                    List<MenuItem> items = new ArrayList<>();
                    if (task.isSuccessful()) {
                        for (QueryDocumentSnapshot doc : task.getResult()) {
                            MenuItem item = doc.toObject(MenuItem.class);
                            item.setId(doc.getId());
                            items.add(item);
                        }
                    }
                    return items;
                });
    }

    public Task<List<Order>> getOrders(String userId) {
        return db.collection("orders")
                .whereEqualTo("userId", userId)
                .orderBy("orderTime", Query.Direction.DESCENDING)
                .get()
                .continueWith(task -> {
                    List<Order> orders = new ArrayList<>();
                    if (task.isSuccessful()) {
                        for (QueryDocumentSnapshot doc : task.getResult()) {
                            Order order = doc.toObject(Order.class);
                            order.setId(doc.getId());
                            orders.add(order);
                        }
                    }
                    return orders;
                });
    }

    public Task<Void> updateCartItemQuantity(String itemId, int newQuantity) {
        return db.collection("cart_items")
                .document(itemId)
                .update("quantity", newQuantity);
    }

    public Task<Void> removeCartItem(String itemId) {
        return db.collection("cart_items")
                .document(itemId)
                .delete();
    }
} 
package com.ashu.canteen.database;

import android.content.Context;
import android.widget.Toast;

import androidx.annotation.NonNull;

import com.ashu.canteen.model.CartItem;
import com.ashu.canteen.model.FoodItem;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QuerySnapshot;
import com.google.firebase.firestore.WriteBatch;
import com.google.firebase.firestore.DocumentSnapshot;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CartManager {
    private static CartManager instance;
    private final FirebaseFirestore db;
    private final FirebaseAuth auth;
    private final Context context;
    private static final String CART_COLLECTION = "cart";

    private CartManager(Context context) {
        this.context = context.getApplicationContext();
        this.db = FirebaseFirestore.getInstance();
        this.auth = FirebaseAuth.getInstance();
    }

    public static CartManager getInstance(Context context) {
        if (instance == null) {
            instance = new CartManager(context);
        }
        return instance;
    }

    public void addToCart(FoodItem foodItem, OnSuccessListener<DocumentReference> onSuccess, OnFailureListener onFailure) {
        try {
            // Check if foodItem is valid
            if (foodItem == null || foodItem.getId() == null) {
                String error = "Invalid food item";
                Toast.makeText(context, error, Toast.LENGTH_SHORT).show();
                if (onFailure != null) {
                    onFailure.onFailure(new Exception(error));
                }
                return;
            }

            // Check if user is logged in
            if (auth.getCurrentUser() == null) {
                String error = "Please login first";
                Toast.makeText(context, error, Toast.LENGTH_SHORT).show();
                if (onFailure != null) {
                    onFailure.onFailure(new Exception(error));
                }
                return;
            }

            String userId = auth.getCurrentUser().getUid();
            
            // First check if the item already exists in cart
            db.collection(CART_COLLECTION)
                    .whereEqualTo("userId", userId)
                    .whereEqualTo("foodItem.id", foodItem.getId())
                    .get()
                    .addOnSuccessListener(queryDocumentSnapshots -> {
                        if (!queryDocumentSnapshots.isEmpty()) {
                            // Item exists, update quantity
                            DocumentSnapshot document = queryDocumentSnapshots.getDocuments().get(0);
                            int currentQuantity = document.getLong("quantity").intValue();
                            
                            db.collection(CART_COLLECTION)
                                    .document(document.getId())
                                    .update("quantity", currentQuantity + 1)
                                    .addOnSuccessListener(aVoid -> {
                                        String message = foodItem.getName() + " quantity updated in cart";
                                        Toast.makeText(context, message, Toast.LENGTH_SHORT).show();
                                        if (onSuccess != null) {
                                            onSuccess.onSuccess(document.getReference());
                                        }
                                    })
                                    .addOnFailureListener(e -> {
                                        String error = "Failed to update cart: " + e.getMessage();
                                        Toast.makeText(context, error, Toast.LENGTH_SHORT).show();
                                        if (onFailure != null) {
                                            onFailure.onFailure(e);
                                        }
                                    });
                        } else {
                            // Item doesn't exist, add new
                            Map<String, Object> cartData = new HashMap<>();
                            cartData.put("userId", userId);
                            cartData.put("foodItem", foodItem);
                            cartData.put("quantity", 1);
                            cartData.put("timestamp", System.currentTimeMillis());
                            
                            db.collection(CART_COLLECTION)
                                    .add(cartData)
                                    .addOnSuccessListener(documentReference -> {
                                        String message = foodItem.getName() + " added to cart";
                                        Toast.makeText(context, message, Toast.LENGTH_SHORT).show();
                                        if (onSuccess != null) {
                                            onSuccess.onSuccess(documentReference);
                                        }
                                    })
                                    .addOnFailureListener(e -> {
                                        String error = "Failed to add to cart: " + e.getMessage();
                                        Toast.makeText(context, error, Toast.LENGTH_SHORT).show();
                                        if (onFailure != null) {
                                            onFailure.onFailure(e);
                                        }
                                    });
                        }
                    })
                    .addOnFailureListener(e -> {
                        String error = "Failed to check cart: " + e.getMessage();
                        Toast.makeText(context, error, Toast.LENGTH_SHORT).show();
                        if (onFailure != null) {
                            onFailure.onFailure(e);
                        }
                    });
        } catch (Exception e) {
            String error = "Error adding to cart: " + e.getMessage();
            Toast.makeText(context, error, Toast.LENGTH_SHORT).show();
            if (onFailure != null) {
                onFailure.onFailure(e);
            }
        }
    }

    public void updateCartItemQuantity(String cartItemId, int newQuantity, OnSuccessListener<Void> onSuccess, OnFailureListener onFailure) {
        try {
            if (cartItemId == null || cartItemId.isEmpty()) {
                String error = "Invalid cart item";
                Toast.makeText(context, error, Toast.LENGTH_SHORT).show();
                if (onFailure != null) {
                    onFailure.onFailure(new Exception(error));
                }
                return;
            }

            if (newQuantity <= 0) {
                // If quantity is 0 or less, remove the item
                deleteCartItem(cartItemId)
                    .addOnSuccessListener(aVoid -> {
                        Toast.makeText(context, "Item removed from cart", Toast.LENGTH_SHORT).show();
                        if (onSuccess != null) {
                            onSuccess.onSuccess(aVoid);
                        }
                    })
                    .addOnFailureListener(e -> {
                        String error = "Failed to remove item: " + e.getMessage();
                        Toast.makeText(context, error, Toast.LENGTH_SHORT).show();
                        if (onFailure != null) {
                            onFailure.onFailure(e);
                        }
                    });
            } else {
                // Update quantity
                db.collection(CART_COLLECTION)
                        .document(cartItemId)
                        .update("quantity", newQuantity)
                        .addOnSuccessListener(aVoid -> {
                            Toast.makeText(context, "Quantity updated", Toast.LENGTH_SHORT).show();
                            if (onSuccess != null) {
                                onSuccess.onSuccess(aVoid);
                            }
                        })
                        .addOnFailureListener(e -> {
                            String error = "Failed to update quantity: " + e.getMessage();
                            Toast.makeText(context, error, Toast.LENGTH_SHORT).show();
                            if (onFailure != null) {
                                onFailure.onFailure(e);
                            }
                        });
            }
        } catch (Exception e) {
            String error = "Error updating cart: " + e.getMessage();
            Toast.makeText(context, error, Toast.LENGTH_SHORT).show();
            if (onFailure != null) {
                onFailure.onFailure(e);
            }
        }
    }

    public void removeFromCart(String cartItemId, OnSuccessListener<Void> onSuccess, OnFailureListener onFailure) {
        try {
            if (cartItemId == null || cartItemId.isEmpty()) {
                String error = "Invalid cart item";
                Toast.makeText(context, error, Toast.LENGTH_SHORT).show();
                if (onFailure != null) {
                    onFailure.onFailure(new Exception(error));
                }
                return;
            }

            db.collection(CART_COLLECTION)
                    .document(cartItemId)
                    .delete()
                    .addOnSuccessListener(aVoid -> {
                        Toast.makeText(context, "Item removed from cart", Toast.LENGTH_SHORT).show();
                        if (onSuccess != null) {
                            onSuccess.onSuccess(aVoid);
                        }
                    })
                    .addOnFailureListener(e -> {
                        String error = "Failed to remove item: " + e.getMessage();
                        Toast.makeText(context, error, Toast.LENGTH_SHORT).show();
                        if (onFailure != null) {
                            onFailure.onFailure(e);
                        }
                    });
        } catch (Exception e) {
            String error = "Error removing from cart: " + e.getMessage();
            Toast.makeText(context, error, Toast.LENGTH_SHORT).show();
            if (onFailure != null) {
                onFailure.onFailure(e);
            }
        }
    }

    public void getCartItems(OnSuccessListener<QuerySnapshot> onSuccess, OnFailureListener onFailure) {
        try {
            if (auth.getCurrentUser() == null) {
                String error = "Please login first";
                Toast.makeText(context, error, Toast.LENGTH_SHORT).show();
                if (onFailure != null) {
                    onFailure.onFailure(new Exception(error));
                }
                return;
            }

            String userId = auth.getCurrentUser().getUid();
            
            db.collection(CART_COLLECTION)
                    .whereEqualTo("userId", userId)
                    .orderBy("timestamp", Query.Direction.DESCENDING)
                    .get()
                    .addOnSuccessListener(onSuccess)
                    .addOnFailureListener(e -> {
                        String error = "Failed to get cart items: " + e.getMessage();
                        Toast.makeText(context, error, Toast.LENGTH_SHORT).show();
                        if (onFailure != null) {
                            onFailure.onFailure(e);
                        }
                    });
        } catch (Exception e) {
            String error = "Error getting cart items: " + e.getMessage();
            Toast.makeText(context, error, Toast.LENGTH_SHORT).show();
            if (onFailure != null) {
                onFailure.onFailure(e);
            }
        }
    }

    public Task<Void> deleteCartItem(String cartItemId) {
        return db.collection(CART_COLLECTION)
                .document(cartItemId)
                .delete();
    }

    public void clearCart(String userId, OnSuccessListener<Void> onSuccess, OnFailureListener onFailure) {
        try {
            if (userId == null || userId.isEmpty()) {
                String error = "Invalid user ID";
                Toast.makeText(context, error, Toast.LENGTH_SHORT).show();
                if (onFailure != null) {
                    onFailure.onFailure(new Exception(error));
                }
                return;
            }

            db.collection(CART_COLLECTION)
                    .whereEqualTo("userId", userId)
                    .get()
                    .addOnSuccessListener(queryDocumentSnapshots -> {
                        WriteBatch batch = db.batch();
                        for (DocumentSnapshot document : queryDocumentSnapshots.getDocuments()) {
                            batch.delete(document.getReference());
                        }
                        batch.commit()
                                .addOnSuccessListener(aVoid -> {
                                    Toast.makeText(context, "Cart cleared", Toast.LENGTH_SHORT).show();
                                    if (onSuccess != null) {
                                        onSuccess.onSuccess(aVoid);
                                    }
                                })
                                .addOnFailureListener(e -> {
                                    String error = "Failed to clear cart: " + e.getMessage();
                                    Toast.makeText(context, error, Toast.LENGTH_SHORT).show();
                                    if (onFailure != null) {
                                        onFailure.onFailure(e);
                                    }
                                });
                    })
                    .addOnFailureListener(e -> {
                        String error = "Failed to get cart items: " + e.getMessage();
                        Toast.makeText(context, error, Toast.LENGTH_SHORT).show();
                        if (onFailure != null) {
                            onFailure.onFailure(e);
                        }
                    });
        } catch (Exception e) {
            String error = "Error clearing cart: " + e.getMessage();
            Toast.makeText(context, error, Toast.LENGTH_SHORT).show();
            if (onFailure != null) {
                onFailure.onFailure(e);
            }
        }
    }
} 
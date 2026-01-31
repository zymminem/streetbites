const { onCall } = require("firebase-functions/v2/https");
const { initializeApp } = require("firebase-admin/app");
const { getFirestore } = require("firebase-admin/firestore");

initializeApp();const db = getFirestore();

// Server-side function to add a new Street Bite vendor
exports.addVendor = onCall(async (request) => {
    // Data sent from your Android App
    const { name, lat, lng, category } = request.data;

    try {
        const docRef = await db.collection("vendors").add({
            name: name,
            location: { lat, lng },
            category: category || "Street Food",
            timestamp: new Date().toISOString()
        });
        return { success: true, id: docRef.id };
    } catch (error) {
        return { success: false, error: error.message };
    }
});
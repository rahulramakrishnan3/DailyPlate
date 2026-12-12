const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_user_123";
const BOB_UID = "bob_user_456";
const TODAY_KEY = "2026-12-12";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

before(async () => {
  const rules = fs.readFileSync("./firestore.rules", "utf8");
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      rules,
      host: emulatorHost,
      port: emulatorPort,
    },
  });
});

after(async () => {
  if (testEnv) {
    await testEnv.cleanup();
  }
});

beforeEach(async () => {
  if (testEnv) {
    await testEnv.clearFirestore();
  }
});

function makeProfile(uid, ts = new Date(Date.now() - 5000)) {
  return {
    userId: uid,
    displayName: "Alice",
    calorieGoal: 2000,
    proteinGoalG: 150,
    carbsGoalG: 200,
    fatGoalG: 67,
    waterGoalMl: 2500,
    dietPreset: "BALANCED",
    createdAt: ts,
    updatedAt: ts,
  };
}

function makeMeal(uid, dateKey = TODAY_KEY, ts = new Date(Date.now() - 5000)) {
  return {
    userId: uid,
    dateKey,
    mealType: "BREAKFAST",
    name: "Greek Yogurt & Berry Bowl",
    servingSize: "1 bowl (250g)",
    calories: 360,
    proteinG: 24,
    carbsG: 42,
    fatG: 10,
    eaten: true,
    createdAt: ts,
    updatedAt: ts,
  };
}

test("Unauthenticated user cannot read or write any DailyPlate collection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();

  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).set(makeProfile(ALICE_UID))
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("meals").get()
  );
  await assertFails(
    unauthDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("meals")
      .doc("meal_1")
      .set(makeMeal(ALICE_UID))
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("dailyWater").get()
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("customFoods").get()
  );
});

test("User nutrition profile: owner create, partial update, shadow field & immutability rejection", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const profileRef = aliceDb.collection("users").doc(ALICE_UID);
  const created = new Date(Date.now() - 10000);

  await assertSucceeds(profileRef.set(makeProfile(ALICE_UID, created)));
  await assertSucceeds(profileRef.get());

  // Cannot list /users collection
  await assertFails(aliceDb.collection("users").get());

  // Valid partial goal update
  await assertSucceeds(
    profileRef.update({
      calorieGoal: 2200,
      proteinGoalG: 175,
      carbsGoalG: 210,
      fatGoalG: 70,
      dietPreset: "HIGH_PROTEIN",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject immutable createdAt modification
  await assertFails(
    profileRef.update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject shadow/ghost field injection
  await assertFails(
    profileRef.update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject out-of-bounds calorieGoal
  await assertFails(
    profileRef.update({
      calorieGoal: 50,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject future timestamp tampering
  await assertFails(
    profileRef.update({
      calorieGoal: 2100,
      updatedAt: new Date(Date.now() + 60000),
    })
  );
});

test("Meals: owner create, toggle eaten, edit macros, delete, and Kotlin-aligned queries succeed", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const mealsCol = aliceDb.collection("users").doc(ALICE_UID).collection("meals");
  const created = new Date(Date.now() - 10000);

  // Create without optional notes and without @DocumentId `id`
  await assertSucceeds(mealsCol.doc("meal_1").set(makeMeal(ALICE_UID, TODAY_KEY, created)));

  // Create with optional notes
  await assertSucceeds(
    mealsCol.doc("meal_2").set({
      ...makeMeal(ALICE_UID, "2026-12-11", created),
      mealType: "LUNCH",
      name: "Grilled Chicken Quinoa Bowl",
      calories: 580,
      proteinG: 46,
      carbsG: 54,
      fatG: 18,
      notes: "Extra lemon dressing",
    })
  );

  // Kotlin-aligned single-date query & 7-day range query
  await assertSucceeds(mealsCol.where("dateKey", "==", TODAY_KEY).get());
  await assertSucceeds(mealsCol.where("dateKey", ">=", "2026-12-06").get());

  // Toggle eaten partial update
  await assertSucceeds(
    mealsCol.doc("meal_1").update({
      eaten: false,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Full meal edit partial update
  await assertSucceeds(
    mealsCol.doc("meal_1").update({
      name: "Protein Yogurt Parfait",
      calories: 410,
      proteinG: 30,
      carbsG: 45,
      fatG: 11,
      eaten: true,
      notes: "Added chia seeds",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject @DocumentId `id` key on create
  await assertFails(
    mealsCol.doc("meal_bad_id").set({
      id: "meal_bad_id",
      ...makeMeal(ALICE_UID, TODAY_KEY, created),
    })
  );

  // Reject invalid mealType casing
  await assertFails(
    mealsCol.doc("meal_bad_type").set({
      ...makeMeal(ALICE_UID, TODAY_KEY, created),
      mealType: "breakfast",
    })
  );

  // Reject invalid dateKey format
  await assertFails(
    mealsCol.doc("meal_bad_date").set({
      ...makeMeal(ALICE_UID, "12/12/2026", created),
    })
  );

  // Reject negative macros
  await assertFails(
    mealsCol.doc("meal_neg").set({
      ...makeMeal(ALICE_UID, TODAY_KEY, created),
      proteinG: -5,
    })
  );

  // Reject immutable createdAt edit
  await assertFails(
    mealsCol.doc("meal_1").update({
      createdAt: new Date(Date.now() - 200),
      updatedAt: new Date(Date.now() - 200),
    })
  );

  // Delete succeeds for owner
  await assertSucceeds(mealsCol.doc("meal_1").delete());
});

test("Daily water logs & custom foods: owner CRUD succeeds and bounds are enforced", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);

  const waterRef = aliceDb
    .collection("users")
    .doc(ALICE_UID)
    .collection("dailyWater")
    .doc(TODAY_KEY);

  await assertSucceeds(
    waterRef.set({
      userId: ALICE_UID,
      dateKey: TODAY_KEY,
      waterMl: 500,
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    waterRef.update({
      waterMl: 1250,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject mismatched dateKey vs doc ID
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("dailyWater")
      .doc("2026-12-13")
      .set({
        userId: ALICE_UID,
        dateKey: TODAY_KEY,
        waterMl: 500,
        createdAt: created,
        updatedAt: created,
      })
  );

  // Custom food CRUD
  const foodRef = aliceDb
    .collection("users")
    .doc(ALICE_UID)
    .collection("customFoods")
    .doc("food_1");

  await assertSucceeds(
    foodRef.set({
      userId: ALICE_UID,
      name: "Matcha Protein Shake",
      defaultMealType: "SNACK",
      servingSize: "1 shaker (350ml)",
      calories: 240,
      proteinG: 28,
      carbsG: 18,
      fatG: 6,
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("customFoods").get()
  );

  await assertSucceeds(foodRef.delete());
});

test("Cross-user isolation: Alice cannot read, list, update, or delete Bob's data", async () => {
  const created = new Date(Date.now() - 10000);
  await testEnv.withSecurityRulesDisabled(async (context) => {
    const adminDb = context.firestore();
    await adminDb.collection("users").doc(BOB_UID).set(makeProfile(BOB_UID, created));
    await adminDb
      .collection("users")
      .doc(BOB_UID)
      .collection("meals")
      .doc("bob_meal")
      .set(makeMeal(BOB_UID, TODAY_KEY, created));
    await adminDb
      .collection("users")
      .doc(BOB_UID)
      .collection("dailyWater")
      .doc(TODAY_KEY)
      .set({
        userId: BOB_UID,
        dateKey: TODAY_KEY,
        waterMl: 1000,
        createdAt: created,
        updatedAt: created,
      });
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();

  await assertFails(aliceDb.collection("users").doc(BOB_UID).get());
  await assertFails(
    aliceDb.collection("users").doc(BOB_UID).update({
      calorieGoal: 1500,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(BOB_UID).collection("meals").get()
  );
  await assertFails(
    aliceDb
      .collection("users")
      .doc(BOB_UID)
      .collection("meals")
      .doc("bob_meal")
      .get()
  );
  await assertFails(
    aliceDb
      .collection("users")
      .doc(BOB_UID)
      .collection("meals")
      .doc("bob_meal")
      .delete()
  );
  await assertFails(
    aliceDb
      .collection("users")
      .doc(BOB_UID)
      .collection("dailyWater")
      .doc(TODAY_KEY)
      .get()
  );
});

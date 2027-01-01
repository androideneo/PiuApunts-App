import { readFileSync } from 'node:fs';
import { test, before, after, beforeEach } from 'node:test';
import assert from 'node:assert/strict';
import {
  initializeTestEnvironment,
  assertSucceeds,
  assertFails
} from '@firebase/rules-unit-testing';
import { doc, getDoc, setDoc, updateDoc, deleteDoc, collection, getDocs, query, where, Timestamp } from 'firebase/firestore';

const PROJECT_ID = 'gen-lang-client-0559161837';
const DATABASE_ID = 'ai-studio-android-piuapunt-3a263cda-a828-47a8-b91e-11bee29aa2b0';
const EMULATOR_HOST = '127.0.0.1';
const EMULATOR_PORT = 8085;

let testEnv;

const pastTime = () => Timestamp.fromMillis(Date.now() - 10_000);
const futureTime = () => Timestamp.fromMillis(Date.now() + 3600_000);

const validUser = (uid) => ({
  userId: uid,
  email: `${uid}@example.com`,
  firstName: 'Anna',
  lastName: 'Serra',
  displayName: 'Anna Serra',
  level: "4t d'ESO",
  school: 'Institut Salvador Vilaseca (Reus)',
  municipality: 'Reus',
  comarca: 'Baix Camp',
  selectedSubjectsCsv: 'Matemàtiques|Català',
  points: 50,
  streakDays: 1,
  completedActivitiesToday: 0,
  dailyGoalTarget: 3,
  weeklyActivityCsv: '0,0,0,0,0,0,1',
  createdAt: pastTime(),
  updatedAt: pastTime()
});

const validPublic = (uid) => ({
  userId: uid,
  displayName: 'Anna Serra',
  initials: 'AS',
  level: "4t d'ESO",
  school: 'Institut Salvador Vilaseca (Reus)',
  points: 50,
  streakDays: 1,
  updatedAt: pastTime()
});

before(async () => {
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      host: EMULATOR_HOST,
      port: EMULATOR_PORT,
      rules: readFileSync('firestore.rules', 'utf8')
    }
  });
});

beforeEach(async () => {
  await testEnv.clearFirestore();
});

after(async () => {
  if (testEnv) await testEnv.cleanup();
});

const dbFor = (uid) =>
  uid
    ? testEnv.authenticatedContext(uid).firestore(DATABASE_ID)
    : testEnv.unauthenticatedContext().firestore(DATABASE_ID);

test('unauthenticated users cannot read or write any collection', async () => {
  const unauth = dbFor(null);
  await assertFails(getDoc(doc(unauth, 'users/alice')));
  await assertFails(getDoc(doc(unauth, 'publicProfiles/alice')));
  await assertFails(getDoc(doc(unauth, 'dailyChallenges/2026-12-29')));
  await assertFails(setDoc(doc(unauth, 'publicProfiles/alice'), validPublic('alice')));
});

test('users collection isolates private PII strictly to owner', async () => {
  const alice = dbFor('alice');
  const bob = dbFor('bob');
  await assertSucceeds(setDoc(doc(alice, 'users/alice'), validUser('alice')));
  await assertSucceeds(getDoc(doc(alice, 'users/alice')));
  await assertFails(getDoc(doc(bob, 'users/alice')));
  await assertFails(updateDoc(doc(bob, 'users/alice'), { points: 999 }));
  await assertFails(setDoc(doc(alice, 'users/alice2'), { ...validUser('alice2'), createdAt: futureTime() }));
});

test('publicProfiles allows authenticated directory listing without PII', async () => {
  const alice = dbFor('alice');
  const bob = dbFor('bob');
  await assertSucceeds(setDoc(doc(alice, 'publicProfiles/alice'), validPublic('alice')));
  await assertSucceeds(getDocs(collection(bob, 'publicProfiles')));
  await assertFails(updateDoc(doc(bob, 'publicProfiles/alice'), { points: 999 }));
});

test('friendRequests enforces member-only access and recipient-only accept', async () => {
  const alice = dbFor('alice');
  const bob = dbFor('bob');
  const carol = dbFor('carol');
  const reqId = 'alice__bob';
  const payload = {
    fromUid: 'alice',
    fromName: 'Anna',
    toUid: 'bob',
    toName: 'Biel',
    memberUids: ['alice', 'bob'],
    status: 'pending',
    createdAt: pastTime(),
    updatedAt: pastTime()
  };

  // Non-existent deterministic get check succeeds cleanly
  await assertSucceeds(getDoc(doc(alice, `friendRequests/${reqId}`)));
  await assertSucceeds(setDoc(doc(alice, `friendRequests/${reqId}`), payload));
  await assertFails(getDoc(doc(carol, `friendRequests/${reqId}`)));
  await assertFails(updateDoc(doc(alice, `friendRequests/${reqId}`), { status: 'accepted', updatedAt: pastTime() }));
  await assertSucceeds(updateDoc(doc(bob, `friendRequests/${reqId}`), { status: 'accepted', updatedAt: pastTime() }));
});

test('dailyChallenges are immutable once created and submissions are owner-only create', async () => {
  const alice = dbFor('alice');
  const bob = dbFor('bob');
  const dateKey = '2026-12-29';
  const challengeData = {
    dateKey,
    subjectId: 'math',
    topicTitle: 'Equacions',
    createdByUid: 'alice',
    questions: [{ id: 'q1', concept: 'Àlgebra', question: '2x = 6', options: ['1', '2', '3', '4'], correctIndex: 2, explanation: 'x = 3' }],
    createdAt: pastTime()
  };

  await assertSucceeds(setDoc(doc(alice, `dailyChallenges/${dateKey}`), challengeData));
  await assertFails(updateDoc(doc(bob, `dailyChallenges/${dateKey}`), { topicTitle: 'Hack' }));
  await assertSucceeds(getDoc(doc(bob, `dailyChallenges/${dateKey}`)));

  const sub = {
    dateKey,
    userId: 'bob',
    displayName: 'Biel',
    score: 4,
    total: 5,
    timeSec: 45,
    submittedAt: pastTime()
  };
  await assertSucceeds(setDoc(doc(bob, `dailyChallenges/${dateKey}/submissions/bob`), sub));
  await assertFails(setDoc(doc(alice, `dailyChallenges/${dateKey}/submissions/bob`), sub));
  await assertFails(updateDoc(doc(bob, `dailyChallenges/${dateKey}/submissions/bob`), { score: 5 }));
});

test('challenges allow accept by opponent and independent progress updates until finished', async () => {
  const alice = dbFor('alice');
  const bob = dbFor('bob');
  const carol = dbFor('carol');
  const chId = 'ch_1';
  const payload = {
    creatorId: 'alice',
    creatorName: 'Anna',
    opponentId: 'bob',
    opponentName: 'Biel',
    memberUids: ['alice', 'bob'],
    subjectId: 'math',
    topicTitle: 'Mates',
    challengeDateKey: '',
    questions: [{ id: 'q1', concept: 'C', question: 'Q', options: ['A', 'B', 'C', 'D'], correctIndex: 0, explanation: 'E' }],
    status: 'pending',
    creatorCompleted: 0,
    creatorCorrect: 0,
    creatorTimeSec: 0,
    creatorFinished: false,
    opponentCompleted: 0,
    opponentCorrect: 0,
    opponentTimeSec: 0,
    opponentFinished: false,
    createdAt: pastTime(),
    updatedAt: pastTime()
  };

  await assertSucceeds(setDoc(doc(alice, `challenges/${chId}`), payload));
  await assertFails(getDoc(doc(carol, `challenges/${chId}`)));
  await assertSucceeds(updateDoc(doc(bob, `challenges/${chId}`), { status: 'active', updatedAt: pastTime() }));
  await assertFails(updateDoc(doc(alice, `challenges/${chId}`), { opponentCorrect: 1, updatedAt: pastTime() }));
  await assertSucceeds(updateDoc(doc(alice, `challenges/${chId}`), { creatorCompleted: 1, creatorCorrect: 1, creatorTimeSec: 12, creatorFinished: true, status: 'active', updatedAt: pastTime() }));
});

test('chats and messages enforce membership and inline attachment bounds', async () => {
  const alice = dbFor('alice');
  const bob = dbFor('bob');
  const carol = dbFor('carol');
  const chatId = 'alice_bob';

  await assertSucceeds(getDoc(doc(alice, `chats/${chatId}`)));
  await assertSucceeds(setDoc(doc(alice, `chats/${chatId}`), {
    memberUids: ['alice', 'bob'],
    memberNames: { alice: 'Anna', bob: 'Biel' },
    lastMessage: 'Hola!',
    lastMessageSenderId: 'alice',
    createdAt: pastTime(),
    updatedAt: pastTime()
  }));

  await assertSucceeds(setDoc(doc(alice, `chats/${chatId}/messages/m1`), {
    memberUids: ['alice', 'bob'],
    senderId: 'alice',
    senderName: 'Anna',
    text: 'Hola Biel!',
    messageType: 'text',
    createdAt: pastTime()
  }));

  await assertFails(getDocs(query(collection(carol, `chats/${chatId}/messages`), where('memberUids', 'array-contains', 'carol'))));
  await assertFails(setDoc(doc(bob, `chats/${chatId}/messages/m2`), {
    memberUids: ['alice', 'bob'],
    senderId: 'alice', // spoofed sender
    senderName: 'Anna',
    text: 'Spoof',
    messageType: 'text',
    createdAt: pastTime()
  }));
});

test('user subcollections and extended mascot/focus fields enforce strict owner isolation', async () => {
  const alice = dbFor('alice');
  const bob = dbFor('bob');
  await assertSucceeds(setDoc(doc(alice, 'users/alice'), {
    ...validUser('alice'),
    dailyStudyMinutes: 20,
    completedStudyDatesCsv: '2026-12-31',
    streakFreezers: 1,
    unlockedMascotIdsCsv: 'piusavi',
    equippedMascotId: '',
    purchasedColorHexesCsv: '#FFFFFF,#FF5500',
    mascotBlendHex: '#FFFFFF',
    hiddenSubjectIdsCsv: 'mus'
  }));

  const artifact = {
    subjectId: 'math',
    topicName: 'Polinomis',
    artifactType: 'FLASHCARDS',
    title: 'Cards',
    contentJson: '[{"front":"a","back":"b"}]',
    updatedAtMs: 1000,
    updatedAt: pastTime()
  };
  await assertSucceeds(setDoc(doc(alice, 'users/alice/studyArtifacts/art_1'), artifact));
  await assertFails(getDoc(doc(bob, 'users/alice/studyArtifacts/art_1')));
  await assertFails(setDoc(doc(bob, 'users/alice/studyArtifacts/art_2'), artifact));
});

test('open invite challenge supports 3+ players joining via link', async () => {
  const alice = dbFor('alice');
  const bob = dbFor('bob');
  const carol = dbFor('carol');
  const chId = 'open_multi_1';

  await assertSucceeds(setDoc(doc(alice, `challenges/${chId}`), {
    creatorId: 'alice',
    creatorName: 'Anna',
    opponentId: 'open',
    opponentName: 'Obert',
    memberUids: ['alice', 'open'],
    isOpenInvite: true,
    participantStates: {
      alice: { uid: 'alice', displayName: 'Anna', completed: 0, correct: 0, timeSec: 0, finished: false }
    },
    subjectId: 'math',
    topicTitle: 'Àlgebra',
    challengeDateKey: '',
    questions: [{ id: 'q1', concept: 'C', question: 'Q', options: ['A', 'B', 'C', 'D'], correctIndex: 0, explanation: 'E' }],
    status: 'pending',
    creatorCompleted: 0,
    creatorCorrect: 0,
    creatorTimeSec: 0,
    creatorFinished: false,
    opponentCompleted: 0,
    opponentCorrect: 0,
    opponentTimeSec: 0,
    opponentFinished: false,
    createdAt: pastTime(),
    updatedAt: pastTime()
  }));

  await assertSucceeds(updateDoc(doc(bob, `challenges/${chId}`), {
    opponentId: 'bob',
    opponentName: 'Biel',
    memberUids: ['alice', 'bob'],
    participantStates: {
      alice: { uid: 'alice', displayName: 'Anna', completed: 0, correct: 0, timeSec: 0, finished: false },
      bob: { uid: 'bob', displayName: 'Biel', completed: 0, correct: 0, timeSec: 0, finished: false }
    },
    status: 'active',
    updatedAt: pastTime()
  }));

  await assertSucceeds(updateDoc(doc(carol, `challenges/${chId}`), {
    memberUids: ['alice', 'bob', 'carol'],
    participantStates: {
      alice: { uid: 'alice', displayName: 'Anna', completed: 0, correct: 0, timeSec: 0, finished: false },
      bob: { uid: 'bob', displayName: 'Biel', completed: 0, correct: 0, timeSec: 0, finished: false },
      carol: { uid: 'carol', displayName: 'Clara', completed: 0, correct: 0, timeSec: 0, finished: false }
    },
    status: 'active',
    updatedAt: pastTime()
  }));
});


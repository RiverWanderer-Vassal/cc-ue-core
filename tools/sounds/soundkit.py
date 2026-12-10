#!/usr/bin/env python3
"""Period sounds from real recordings: the building blocks (docs/period-sounds.md).

Game-neutral. Each game keeps its own script (CCN: tools/sounds_period.py) that names its recordings and says what each
sound is made of; this module only cuts, layers and writes. Needs numpy, scipy and ffmpeg (for reading any format).

  from soundkit import *
  shots = cut_all(load('Black Powder.wav'), gap=0.4, length=0.65)        # the separate shots in a recording
  save(out, 'musket_3', massed(shots, 120, 0.26, 0.45, 1.0, rng))            # a battalion's volley
  save(out, 'melee', finish(clashes(hits, 5, 1.6, rng)))                  # five strikes over 1.6 s

Every function is deterministic given the numpy Generator passed in (default_rng(seed)), so a rebuild gives the same files.
"""
import os, subprocess, wave
import numpy as np
from scipy.signal import butter, lfilter

SR = 44100   # 44.1 kHz mono, 16-bit, as the modules' sounds

def load(f):
    """Any audio file as mono floats at SR, peak 1 (ffmpeg decodes it)."""
    raw = subprocess.run(['ffmpeg', '-v', 'error', '-i', f, '-ac', '1', '-ar', str(SR), '-f', 'f32le', '-'], capture_output=True, check=True).stdout
    x = np.frombuffer(raw, dtype=np.float32).astype(np.float64)
    return x / max(1e-9, np.abs(x).max())

def onsets(x, gap=0.25, rel=0.3):
    """Sample indexes where a sound starts: the envelope rising through rel of its peak, at least gap seconds apart."""
    env = np.convolve(np.abs(x), np.ones(441) / 441, 'same'); th = rel * env.max(); out = []; last = -1e9
    for i in range(1, len(env)):
        if env[i] >= th and env[i - 1] < th and i - last > gap * SR: out.append(i); last = i
    return out

def seg(x, at, before=0.02, length=0.6):
    """length seconds from just before sample at, faded at the end so the cut does not click."""
    a = max(0, at - int(before * SR)); s = x[a:a + int(length * SR)].copy()
    n = min(len(s), int(0.08 * SR)); s[-n:] *= np.linspace(1, 0, n)
    return s

def cut_all(x, gap=0.3, length=0.4):
    """Every separate hit or shot in a recording of several."""
    return [seg(x, o, length=length) for o in onsets(x, gap=gap)]

def trim(x, rel=0.08):
    """From where the sound starts (a recording's silent lead-in taken off)."""
    env = np.convolve(np.abs(x), np.ones(441) / 441, 'same'); i = int(np.argmax(env > rel * env.max()))
    return x[max(0, i - 200):].copy()

def pitch(s, f):
    """Resampled by f (f > 1 higher and shorter): small changes (0.93 to 1.06) make one recording into many."""
    idx = np.arange(0, len(s) - 1, f); return np.interp(idx, np.arange(len(s)), s)

def highpass(x, f):
    """A gentle one-pole high-pass: a brighter, sharper version (CCN: canister from the cannon)."""
    a = np.exp(-2 * np.pi * f / SR); y = np.zeros_like(x); px = py = 0.0
    for i in range(len(x)): y[i] = a * (py + x[i] - px); px = x[i]; py = y[i]
    return y

def mix(length, parts):
    """parts: (sound, start seconds, gain) laid into length seconds."""
    out = np.zeros(int(length * SR))
    for s, at, g in parts:
        i = int(at * SR); n = min(len(s), len(out) - i)
        if n > 0: out[i:i + n] += g * s[:n]
    return out

def finish(x, peak=0.85, fade=0.35):
    """Faded out at the end and set to the peak level (all sounds of a set at one level; the game sets loudness)."""
    n = min(len(x), int(fade * SR)); x[-n:] *= np.linspace(1, 0, n) ** 2
    return x * (peak / max(1e-9, np.abs(x).max()))

def save(out, name, x):
    """out/snd_<name>.wav, 44.1 kHz mono 16-bit."""
    os.makedirs(out, exist_ok=True)
    with wave.open(os.path.join(out, 'snd_' + name + '.wav'), 'wb') as w:
        w.setnchannels(1); w.setsampwidth(2); w.setframerate(SR)
        w.writeframes((np.clip(x, -1, 1) * 32767).astype('<i2').tobytes())

def lowpass(x, f):
    """Second-order low-pass at f Hz: distance, the weight of a mass of shots, an echo off the ground."""
    b, a = butter(2, f / (SR / 2)); return lfilter(b, a, x)

def echo(x, taps):
    """taps: (delay seconds, gain, low-pass Hz): delayed, duller copies, the crash rolling back off ground and woods."""
    y = x.copy()
    for t, g, f in taps:
        i = int(t * SR); y += g * lowpass(np.concatenate([np.zeros(i), x]), f)[:len(x)]
    return y

ECHO = [(0.13, 0.35, 2500), (0.31, 0.28, 1500), (0.55, 0.22, 900), (0.9, 0.10, 600), (1.4, 0.06, 400)]

def massed(shots, n, attack, stragglers, tail, rng, late=0.12, body=2.5, echoes=ECHO):
    """A formed body firing together (Mark, 18 Nov 2026: a volley must sound like 150-200 muskets, not a few shots):
    n shots, most inside attack seconds of the word of command (a gamma spread), the late fraction straggling up to
    stragglers seconds after; each from a place along the line (farther: duller, quieter); the low boom of the mass
    added (body); then the echoes. Finished. CCN: 70 shots for one die ... 210 for six; one die is still a whole line."""
    far = [[lowpass(pitch(s, f), 5000 - 3800 * d) * (1.0 - 0.6 * d) for s in shots for f in (0.9, 0.97, 1.04)] for d in np.linspace(0, 1, 6)]
    parts = []
    for k in range(n):
        d = rng.uniform(0, 1); pool = far[min(5, int(d * 6))]
        t = rng.gamma(2.0, attack / 4) if rng.uniform() >= late else attack + rng.uniform(0, stragglers)
        parts.append((pool[rng.integers(len(pool))], 0.03 + t, rng.uniform(0.5, 1.0)))
    x = mix(attack + stragglers + tail + 0.8, parts)
    x = x + body * lowpass(x, 180)
    return finish(echo(x, echoes), peak=0.9, fade=0.9)

def volley(shots, n, spread, rng, length=None):
    """n shots ragged over spread seconds: a skirmish line or a few files, not a formed body (use massed for that)."""
    length = length or 1.3 + spread
    return mix(length, [(pitch(shots[k % len(shots)], rng.uniform(0.93, 1.05)), 0.02 + rng.uniform(0, spread) * (k > 0), rng.uniform(0.55, 1.0)) for k in range(n)])

def clashes(hits, n, length, rng, head=0.0, gain=(0.6, 1.0), extra=()):
    """n strikes from the pool at irregular intervals (wider when few), from head seconds; extra: (pool, count, gain)
    sounds scattered among them (CCN: a musket shot or two in an infantry melee)."""
    parts = []; t = 0.03 + head
    for k in range(n):
        parts.append((pitch(hits[rng.integers(len(hits))], rng.uniform(0.95, 1.06)), t, rng.uniform(*gain)))
        t += rng.uniform(0.12, 0.30) * (1.5 if n <= 3 else 1)
    for pool, count, g in extra:
        for k in range(count): parts.append((pitch(pool[rng.integers(len(pool))], rng.uniform(0.95, 1.05)), rng.uniform(head + 0.1, max(head + 0.2, length - 0.6)), g))
    return mix(length, parts)

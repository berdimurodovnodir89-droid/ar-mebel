# 3D mebel modellari (GLB) va katalog miniaturalarini yaratish.
# Ishga tushirish: python3 gen_models.py <assets_papka>
import sys, os, numpy as np, trimesh
from trimesh.visual.material import PBRMaterial

OUT = sys.argv[1] if len(sys.argv) > 1 else "assets"
os.makedirs(f"{OUT}/models", exist_ok=True)
os.makedirs(f"{OUT}/thumbs", exist_ok=True)

def col(h, rough=0.7, metal=0.0):
    h = h.lstrip("#")
    return [int(h[i:i+2], 16) for i in (0, 2, 4)] + [255], rough, metal

def box(sx, sy, sz, x=0, y=0, z=0):          # y — balandlik, pastki tomoni y da
    m = trimesh.creation.box(extents=[sx, sy, sz])
    m.apply_translation([x, y + sy / 2, z]); return m

def cyl(r, h, x=0, y=0, z=0, sec=32):
    m = trimesh.creation.cylinder(radius=r, height=h, sections=sec)
    m.apply_transform(trimesh.transformations.rotation_matrix(-np.pi / 2, [1, 0, 0]))
    m.apply_translation([x, y + h / 2, z]); return m

def cone(r, h, x=0, y=0, z=0):
    m = trimesh.creation.cone(radius=r, height=h, sections=32)
    m.apply_transform(trimesh.transformations.rotation_matrix(-np.pi / 2, [1, 0, 0]))
    m.apply_translation([x, y, z]); return m

def sph(r, x=0, y=0, z=0):
    m = trimesh.creation.icosphere(subdivisions=2, radius=r)
    m.apply_translation([x, y, z]); return m

WOOD, DARK, OAK = col("#B07A4A"), col("#5B3A24"), col("#D2A679")
FAB_BLUE, FAB_GREY, FAB_BEIGE = col("#3E6FA8", .9), col("#8A8F98", .9), col("#D9C7A7", .9)
WHITE, BLACK, METAL = col("#F1EEE8", .5), col("#2B2B2B", .4), col("#B8BCC2", .3, .9)
GREEN, POT, LAMP = col("#3F8F46", .8), col("#C4693D", .8), col("#FFF2C6", .3)

def legs4(w, d, h, r=0.022, inset=0.04, m=DARK, y=0):
    return [(cyl(r, h, sx * (w / 2 - inset), y, sz * (d / 2 - inset)), m) for sx in (-1, 1) for sz in (-1, 1)]

def chair():
    p = legs4(0.44, 0.44, 0.45, 0.018)
    p += [(box(0.46, 0.05, 0.46, y=0.45), WOOD), (box(0.46, 0.45, 0.04, y=0.5, z=-0.21), WOOD)]
    return p
def table():
    return legs4(1.4, 0.8, 0.72, 0.03, 0.08) + [(box(1.4, 0.04, 0.8, y=0.72), OAK)]
def sofa():
    p = [(box(2.0, 0.42, 0.9, y=0.08), FAB_BLUE), (box(2.0, 0.45, 0.2, y=0.5, z=-0.35), FAB_BLUE),
         (box(0.18, 0.25, 0.9, x=-0.91, y=0.5), FAB_BLUE), (box(0.18, 0.25, 0.9, x=0.91, y=0.5), FAB_BLUE),
         (box(0.9, 0.12, 0.65, x=-0.46, y=0.5, z=0.08), FAB_GREY), (box(0.9, 0.12, 0.65, x=0.46, y=0.5, z=0.08), FAB_GREY)]
    return p + legs4(1.9, 0.8, 0.08, 0.025, 0.05, BLACK)
def armchair():
    p = [(box(0.85, 0.35, 0.85, y=0.1), FAB_BEIGE), (box(0.85, 0.5, 0.18, y=0.45, z=-0.33), FAB_BEIGE),
         (box(0.15, 0.25, 0.85, x=-0.35, y=0.45), FAB_BEIGE), (box(0.15, 0.25, 0.85, x=0.35, y=0.45), FAB_BEIGE),
         (box(0.55, 0.1, 0.62, y=0.45, z=0.07), WHITE)]
    return p + legs4(0.8, 0.8, 0.1, 0.02, 0.05, DARK)
def bed():
    return [(box(1.6, 0.3, 2.05, y=0.05), DARK), (box(1.52, 0.2, 1.95, y=0.35), WHITE),
            (box(1.6, 0.6, 0.08, y=0.3, z=-1.0), DARK), (box(0.55, 0.12, 0.35, x=-0.38, y=0.55, z=-0.72), FAB_GREY),
            (box(0.55, 0.12, 0.35, x=0.38, y=0.55, z=-0.72), FAB_GREY), (box(1.54, 0.05, 1.2, y=0.55, z=0.35), FAB_BLUE)] \
           + legs4(1.5, 1.95, 0.05, 0.03, 0.05, BLACK)
def bookshelf():
    p = [(box(0.8, 1.8, 0.03, z=-0.135), OAK), (box(0.03, 1.8, 0.3, x=-0.385), OAK), (box(0.03, 1.8, 0.3, x=0.385), OAK)]
    cols = [col("#C0392B"), col("#2E86C1"), col("#F1C40F"), col("#27AE60"), col("#8E44AD")]
    for i, y in enumerate([0.0, 0.44, 0.88, 1.32, 1.77]):
        p.append((box(0.8, 0.03, 0.3, y=y), OAK))
        if y < 1.7:
            x = -0.34
            for k in range(6):
                w = 0.05 + 0.02 * ((k + i) % 3); h = 0.26 + 0.04 * ((k * 2 + i) % 3)
                p.append((box(w, h, 0.2, x=x + w / 2, y=y + 0.03), cols[(k + i) % 5])); x += w + 0.015
    return p
def tvstand():
    return [(box(1.6, 0.45, 0.4, y=0.08), WHITE), (box(0.02, 0.4, 0.38, x=-0.27, y=0.1), DARK),
            (box(0.02, 0.4, 0.38, x=0.27, y=0.1), DARK)] + legs4(1.5, 0.35, 0.08, 0.02, 0.05, METAL) + \
           [(box(0.3, 0.03, 0.2, y=0.53), BLACK), (box(0.05, 0.12, 0.05, y=0.55), BLACK), (box(1.23, 0.71, 0.05, y=0.66), BLACK)]
def floorlamp():
    return [(cyl(0.16, 0.03), BLACK), (cyl(0.015, 1.45, y=0.03), METAL), (cone(0.22, 0.32, y=1.38), LAMP)]
def plant():
    p = [(cyl(0.16, 0.32, sec=24), POT), (cyl(0.15, 0.02, y=0.3), DARK), (cyl(0.02, 0.35, y=0.3), DARK)]
    for (x, y, z, r) in [(0, .8, 0, .18), (.12, .68, .05, .14), (-.11, .7, -.04, .14), (.03, .95, -.06, .12), (-.05, .62, .1, .12)]:
        p.append((sph(r, x, y, z), GREEN))
    return p
def coffeetable():
    return [(cyl(0.45, 0.04, y=0.4, sec=48), OAK), (cyl(0.04, 0.38, y=0.02), METAL), (cyl(0.25, 0.02, sec=48), METAL)]
def wardrobe():
    return [(box(1.0, 1.9, 0.58, y=0.05), WHITE), (box(0.005, 1.85, 0.005, y=0.08, z=0.29), DARK),
            (box(0.02, 0.25, 0.03, x=-0.06, y=0.95, z=0.3), METAL), (box(0.02, 0.25, 0.03, x=0.06, y=0.95, z=0.3), METAL)] \
           + legs4(0.95, 0.5, 0.05, 0.02, 0.05, BLACK)
def stool():
    return [(cyl(0.18, 0.05, y=0.6), OAK)] + [(cyl(0.015, 0.6, 0.12 * np.cos(a), 0, 0.12 * np.sin(a)), DARK)
                                               for a in np.linspace(0, 2 * np.pi, 4)[:-1]] + [(cyl(0.12, 0.02, y=0.22), DARK)]

MODELS = [("chair", chair), ("table", table), ("sofa", sofa), ("armchair", armchair), ("bed", bed),
          ("bookshelf", bookshelf), ("tvstand", tvstand), ("floorlamp", floorlamp), ("plant", plant),
          ("coffeetable", coffeetable), ("wardrobe", wardrobe), ("stool", stool)]

def thumb(parts, path, S=512):
    # Oddiy z-bufer rasterizatori (yumshoq soya bilan), 4x katta chizib kichraytiriladi
    from PIL import Image
    a, e = np.radians(-35), np.radians(24)
    Ry = np.array([[np.cos(a), 0, np.sin(a)], [0, 1, 0], [-np.sin(a), 0, np.cos(a)]])
    Rx = np.array([[1, 0, 0], [0, np.cos(e), -np.sin(e)], [0, np.sin(e), np.cos(e)]])
    R = Rx @ Ry
    light = np.array([0.35, 0.8, 0.6]); light /= np.linalg.norm(light)
    allv = np.vstack([m.vertices for m, _ in parts]) @ R.T
    lo, hi = allv.min(0), allv.max(0); c = (lo + hi) / 2; sc = 0.86 * S / (hi - lo)[:2].max()
    img = np.zeros((S, S, 4)); zb = np.full((S, S), -1e9)
    for m, (rgba, _, _) in parts:
        v = m.vertices @ R.T; n = m.face_normals @ R.T
        P = np.c_[(v[:, 0] - c[0]) * sc + S / 2, S / 2 - (v[:, 1] - c[1]) * sc, v[:, 2]]
        base = np.array(rgba[:3]) / 255
        for f, nn in zip(m.faces, n):
            if nn[2] < -1e-6: continue
            t = P[f]; x0, y0 = np.floor(t[:, :2].min(0)).astype(int); x1, y1 = np.ceil(t[:, :2].max(0)).astype(int)
            x0, y0 = max(x0, 0), max(y0, 0); x1, y1 = min(x1, S - 1), min(y1, S - 1)
            if x1 < x0 or y1 < y0: continue
            xs, ys = np.meshgrid(np.arange(x0, x1 + 1) + .5, np.arange(y0, y1 + 1) + .5)
            (ax_, ay, az), (bx, by, bz), (cx, cy, cz) = t
            d = (by - cy) * (ax_ - cx) + (cx - bx) * (ay - cy)
            if abs(d) < 1e-9: continue
            w1 = ((by - cy) * (xs - cx) + (cx - bx) * (ys - cy)) / d
            w2 = ((cy - ay) * (xs - cx) + (ax_ - cx) * (ys - cy)) / d
            w3 = 1 - w1 - w2; inside = (w1 >= -1e-4) & (w2 >= -1e-4) & (w3 >= -1e-4)
            z = w1 * az + w2 * bz + w3 * cz
            sub = zb[y0:y1 + 1, x0:x1 + 1]; upd = inside & (z > sub)
            sub[upd] = z[upd]
            shade = 0.5 + 0.5 * max(0.0, float(nn @ light)) + 0.12 * nn[1]
            img[y0:y1 + 1, x0:x1 + 1][upd] = [*np.clip(base * shade, 0, 1), 1]
    Image.fromarray((img * 255).astype(np.uint8)).resize((256, 256), Image.LANCZOS).save(path)

for name, fn in MODELS:
    parts = fn(); scene = trimesh.Scene()
    for i, (m, (rgba, rough, metal)) in enumerate(parts):
        m = m.copy(); m.visual = trimesh.visual.TextureVisuals(material=PBRMaterial(
            baseColorFactor=rgba, roughnessFactor=rough, metallicFactor=metal))
        scene.add_geometry(m, node_name=f"{name}_{i}")
    scene.export(f"{OUT}/models/{name}.glb")
    thumb(parts, f"{OUT}/thumbs/{name}.png")
    print(name, os.path.getsize(f"{OUT}/models/{name}.glb"))

# Ilova belgisi (ikonka): ko'k fon, sariq "AR" va divan
if len(sys.argv) > 2:
    from PIL import Image, ImageDraw
    RES = sys.argv[2]
    sofa_img = Image.open(f"{OUT}/thumbs/sofa.png").convert("RGBA")
    for folder, px in [("mipmap-mdpi", 48), ("mipmap-hdpi", 72), ("mipmap-xhdpi", 96),
                       ("mipmap-xxhdpi", 144), ("mipmap-xxxhdpi", 192)]:
        S = 512
        icon = Image.new("RGBA", (S, S), (0, 0, 0, 0)); d = ImageDraw.Draw(icon)
        d.rounded_rectangle([16, 16, S - 16, S - 16], radius=110, fill=(0, 88, 163, 255))
        d.ellipse([90, 300, 422, 400], fill=(255, 218, 26, 255))
        icon.alpha_composite(sofa_img.resize((360, 360)), (76, 60))
        os.makedirs(f"{RES}/{folder}", exist_ok=True)
        icon.resize((px, px), Image.LANCZOS).save(f"{RES}/{folder}/ic_launcher.png")

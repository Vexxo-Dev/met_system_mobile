from pathlib import Path

from PIL import Image, ImageDraw, ImageFont


ROOT = Path(__file__).parent
screens = sorted(ROOT.glob("*.png"))
columns = 4
cell_width = 220
cell_height = 500
rows = (len(screens) + columns - 1) // columns
sheet = Image.new("RGB", (columns * cell_width, rows * cell_height), "#f4f5f7")
draw = ImageDraw.Draw(sheet)
font = ImageFont.load_default()

for index, path in enumerate(screens):
    column = index % columns
    row = index // columns
    x = column * cell_width
    y = row * cell_height
    title = path.stem.replace("_", " ").title()
    draw.text((x + 10, y + 8), title, fill="#112d4e", font=font)
    image = Image.open(path).convert("RGB")
    image.thumbnail((cell_width - 20, cell_height - 42))
    image_x = x + (cell_width - image.width) // 2
    sheet.paste(image, (image_x, y + 30))

sheet.save(ROOT / "contact_sheet.png")

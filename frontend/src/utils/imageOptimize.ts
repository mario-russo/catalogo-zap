/**
 * Resizes and compresses an image file in the browser via Canvas into an optimized JPEG
 * so store logos always stay well below WhatsApp's ~300KB link preview limit and product
 * photos load quickly on mobile 4G.
 */
export async function optimizeImageForUpload(
  file: File,
  options: { maxSize: number; square?: boolean; quality?: number }
): Promise<File> {
  const { maxSize, square = false, quality = 0.85 } = options;

  const bitmap = await createImageBitmap(file);
  try {
    let sx = 0;
    let sy = 0;
    let sw = bitmap.width;
    let sh = bitmap.height;
    let dw: number;
    let dh: number;

    if (square) {
      const side = Math.min(bitmap.width, bitmap.height);
      sx = Math.floor((bitmap.width - side) / 2);
      sy = Math.floor((bitmap.height - side) / 2);
      sw = side;
      sh = side;
      dw = Math.min(maxSize, side);
      dh = dw;
    } else {
      const scale = Math.min(1, maxSize / Math.max(bitmap.width, bitmap.height));
      dw = Math.max(1, Math.round(bitmap.width * scale));
      dh = Math.max(1, Math.round(bitmap.height * scale));
    }

    const canvas = document.createElement('canvas');
    canvas.width = dw;
    canvas.height = dh;

    const ctx = canvas.getContext('2d');
    if (!ctx) return file;

    // White background prevents transparent PNGs from turning black in JPEG
    ctx.fillStyle = '#FFFFFF';
    ctx.fillRect(0, 0, dw, dh);
    ctx.drawImage(bitmap, sx, sy, sw, sh, 0, 0, dw, dh);

    const blob = await new Promise<Blob | null>((resolve) =>
      canvas.toBlob(resolve, 'image/jpeg', quality)
    );
    if (!blob) return file;

    const baseName = file.name.replace(/\.[^.]+$/, '') || 'image';
    return new File([blob], `${baseName}.jpg`, { type: 'image/jpeg' });
  } finally {
    bitmap.close();
  }
}

// ===================================================================
// NEW EKVIRA MEDICAL AND GENERAL STORES, CHOPDA
// Frontend Application JS
// ===================================================================

function toggleMobileSidebar() {
    const sidebar = document.getElementById('appSidebar');
    const overlay = document.getElementById('sidebarOverlay');
    if (!sidebar) return;

    const isOpen = sidebar.classList.contains('open');
    if (isOpen) {
        closeMobileSidebar();
    } else {
        sidebar.classList.add('open');
        if (overlay) overlay.classList.add('active');
        document.body.style.overflow = 'hidden'; // prevent background scrolling
    }
}

function closeMobileSidebar() {
    const sidebar = document.getElementById('appSidebar');
    const overlay = document.getElementById('sidebarOverlay');
    if (sidebar) sidebar.classList.remove('open');
    if (overlay) overlay.classList.remove('active');
    document.body.style.overflow = '';
}

document.addEventListener('DOMContentLoaded', () => {
    // Mobile navigation links click should close sidebar
    const navLinks = document.querySelectorAll('.sidebar-nav .nav-link');
    navLinks.forEach(link => {
        link.addEventListener('click', () => {
            if (window.innerWidth <= 992) {
                closeMobileSidebar();
            }
        });
    });

    // Close on escape key
    document.addEventListener('keydown', (e) => {
        if (e.key === 'Escape') {
            closeMobileSidebar();
        }
    });
});

// Toast notification utility
function showToast(message, type = 'success') {
    let container = document.getElementById('toastContainer');
    if (!container) {
        container = document.createElement('div');
        container.id = 'toastContainer';
        container.style.cssText = `
            position: fixed;
            top: 20px;
            right: 20px;
            z-index: 99999;
            display: flex;
            flex-direction: column;
            gap: 10px;
            max-width: 90vw;
        `;
        document.body.appendChild(container);
    }

    const toast = document.createElement('div');
    const bgColor = type === 'success' ? '#0d9488' : (type === 'danger' ? '#ef4444' : '#0284c7');

    toast.style.cssText = `
        background: ${bgColor};
        color: #ffffff;
        padding: 12px 20px;
        border-radius: 10px;
        font-size: 14px;
        font-weight: 500;
        box-shadow: 0 8px 24px rgba(0,0,0,0.2);
        display: flex;
        align-items: center;
        gap: 10px;
        opacity: 0;
        transform: translateY(-10px);
        transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
    `;

    toast.innerHTML = `<i class="fa-solid fa-${type === 'success' ? 'circle-check' : (type === 'danger' ? 'triangle-exclamation' : 'circle-info')}"></i> <span>${message}</span>`;
    container.appendChild(toast);

    setTimeout(() => {
        toast.style.opacity = '1';
        toast.style.transform = 'translateY(0)';
    }, 10);

    setTimeout(() => {
        toast.style.opacity = '0';
        toast.style.transform = 'translateY(-10px)';
        setTimeout(() => toast.remove(), 300);
    }, 3800);
}

// Format Currency
function formatCurrency(num) {
    if (isNaN(num)) return '₹ 0.00';
    return '₹ ' + Number(num).toLocaleString('en-IN', {
        minimumFractionDigits: 2,
        maximumFractionDigits: 2
    });
}

// Audio Chime for Scan Success (HTML5 Web Audio API)
function playScanSuccessBeep() {
    try {
        const AudioCtx = window.AudioContext || window.webkitAudioContext;
        if (!AudioCtx) return;
        const ctx = new AudioCtx();
        const osc = ctx.createOscillator();
        const gain = ctx.createGain();

        osc.type = 'sine';
        // 2-tone melodic chime
        osc.frequency.setValueAtTime(659.25, ctx.currentTime); // E5
        osc.frequency.setValueAtTime(880, ctx.currentTime + 0.12); // A5

        gain.gain.setValueAtTime(0.25, ctx.currentTime);
        gain.gain.exponentialRampToValueAtTime(0.01, ctx.currentTime + 0.45);

        osc.connect(gain);
        gain.connect(ctx.destination);
        osc.start();
        osc.stop(ctx.currentTime + 0.45);

        // Haptic vibration on mobile
        if (navigator.vibrate) {
            navigator.vibrate([100, 50, 100]);
        }
    } catch (e) {
        console.warn("Audio feedback error:", e);
    }
}

// Robust QR Scanner from captured/uploaded image file (handles high-res phone camera photos)
async function scanQrFromImageFile(file) {
    if (!file) throw new Error("No image file selected");

    // 1. Try native BarcodeDetector first if supported (fast & accurate on Android Chrome)
    if ('BarcodeDetector' in window) {
        try {
            const detector = new BarcodeDetector({ formats: ['qr_code'] });
            const bitmap = await createImageBitmap(file);
            const codes = await detector.detect(bitmap);
            if (bitmap.close) bitmap.close();
            if (codes && codes.length > 0 && codes[0].rawValue) {
                return codes[0].rawValue;
            }
        } catch (e) {
            console.warn("BarcodeDetector image scan fallback:", e);
        }
    }

    // 2. Ensure hidden scratch element exists for isolated Html5Qrcode file scan
    let scratchId = 'qr-file-scratch-reader';
    let scratchEl = document.getElementById(scratchId);
    if (!scratchEl) {
        scratchEl = document.createElement('div');
        scratchEl.id = scratchId;
        scratchEl.style.display = 'none';
        document.body.appendChild(scratchEl);
    }
    const fileScanner = new Html5Qrcode(scratchId);

    // 3. Try scanning resized image (1024px max) first since 12MP-48MP phone photos often overwhelm JS decoders
    try {
        const resizedFile = await resizeImageFileForQr(file, 1024);
        return await fileScanner.scanFile(resizedFile, false);
    } catch (e1) {
        // 4. Fallback to original file
        try {
            return await fileScanner.scanFile(file, false);
        } catch (e2) {
            // 5. Fallback to smaller 640px high-contrast image
            const smallFile = await resizeImageFileForQr(file, 640);
            return await fileScanner.scanFile(smallFile, false);
        }
    } finally {
        try { fileScanner.clear(); } catch (ignored) {}
    }
}

function resizeImageFileForQr(file, maxDim) {
    return new Promise((resolve, reject) => {
        const img = new Image();
        const url = URL.createObjectURL(file);
        img.onload = () => {
            try {
                URL.revokeObjectURL(url);
                let w = img.width;
                let h = img.height;
                if (w > maxDim || h > maxDim) {
                    if (w >= h) {
                        h = Math.round((h * maxDim) / w);
                        w = maxDim;
                    } else {
                        w = Math.round((w * maxDim) / h);
                        h = maxDim;
                    }
                }
                const canvas = document.createElement('canvas');
                canvas.width = w;
                canvas.height = h;
                const ctx = canvas.getContext('2d');
                ctx.fillStyle = '#ffffff';
                ctx.fillRect(0, 0, w, h);
                ctx.drawImage(img, 0, 0, w, h);
                canvas.toBlob((blob) => {
                    if (blob) {
                        resolve(new File([blob], 'qr-scan.jpg', { type: 'image/jpeg' }));
                    } else {
                        reject(new Error('Canvas conversion failed'));
                    }
                }, 'image/jpeg', 0.92);
            } catch (err) {
                reject(err);
            }
        };
        img.onerror = (err) => {
            URL.revokeObjectURL(url);
            reject(err);
        };
        img.src = url;
    });
}

function isLiveCameraSupported() {
    return !!(window.isSecureContext && navigator.mediaDevices && navigator.mediaDevices.getUserMedia);
}

function getHttpsSwitchUrl() {
    return `https://${window.location.hostname}:8443${window.location.pathname}${window.location.search}`;
}

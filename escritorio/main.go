package main

import (
	"embed"
	"io/fs"
	"net"
	"net/http"
	"os"
	"os/exec"
	"path/filepath"
	"syscall"
	"time"
	"unsafe"

	"github.com/jchv/go-webview2"
)

//go:embed web
var contenido embed.FS

const puerto = "127.0.0.1:47831"
const marca = "/__cuisiland"

var (
	user32      = syscall.NewLazyDLL("user32.dll")
	showWindow  = user32.NewProc("ShowWindow")
	messageBoxW = user32.NewProc("MessageBoxW")
)

func mensaje(titulo, texto string) {
	t, _ := syscall.UTF16PtrFromString(titulo)
	m, _ := syscall.UTF16PtrFromString(texto)
	messageBoxW.Call(0, uintptr(unsafe.Pointer(m)), uintptr(unsafe.Pointer(t)), 0x40)
}

func seguridad(h http.Handler) http.Handler {
	return http.HandlerFunc(func(w http.ResponseWriter, r *http.Request) {
		if r.Method != http.MethodGet && r.Method != http.MethodHead {
			http.Error(w, "", http.StatusMethodNotAllowed)
			return
		}
		x := w.Header()
		x.Set("Content-Security-Policy", "default-src 'none'; script-src 'self' 'unsafe-inline'; style-src 'self' 'unsafe-inline'; font-src data:; img-src 'self' data:; connect-src 'self'; base-uri 'none'; form-action 'self'; frame-ancestors 'none'")
		x.Set("X-Frame-Options", "DENY")
		x.Set("X-Content-Type-Options", "nosniff")
		x.Set("Referrer-Policy", "no-referrer")
		x.Set("Cache-Control", "no-store")
		h.ServeHTTP(w, r)
	})
}

func yaAbierto() bool {
	c := http.Client{Timeout: 800 * time.Millisecond}
	r, err := c.Get("http://" + puerto + marca)
	if err != nil {
		return false
	}
	r.Body.Close()
	return r.StatusCode == 200
}

func main() {
	sitio, _ := fs.Sub(contenido, "web")
	mux := http.NewServeMux()
	mux.HandleFunc(marca, func(w http.ResponseWriter, r *http.Request) { w.Write([]byte("ok")) })
	mux.Handle("/", http.FileServer(http.FS(sitio)))

	ln, err := net.Listen("tcp", puerto)
	if err != nil {
		if yaAbierto() {
			mensaje("CuisiLand", "CuisiLand ya está abierto en este computador.")
			return
		}
		ln, err = net.Listen("tcp", "127.0.0.1:0")
		if err != nil {
			mensaje("CuisiLand", "No se pudo iniciar CuisiLand.")
			return
		}
	}
	go http.Serve(ln, seguridad(mux))
	url := "http://" + ln.Addr().String() + "/CuisiLand.html"

	datos := filepath.Join(os.Getenv("LOCALAPPDATA"), "CuisiLand")
	os.MkdirAll(datos, 0o755)

	w := webview2.NewWithOptions(webview2.WebViewOptions{
		Debug:     false,
		AutoFocus: true,
		DataPath:  datos,
		WindowOptions: webview2.WindowOptions{
			Title:  "CuisiLand",
			Width:  1280,
			Height: 800,
			IconId: 2,
			Center: true,
		},
	})
	if w == nil {
		exec.Command("rundll32", "url.dll,FileProtocolHandler", url).Start()
		mensaje("CuisiLand", "CuisiLand se abrió en tu navegador.\n\nPara usarlo en su propia ventana instala Microsoft Edge WebView2 Runtime.\n\nCierra este mensaje cuando termines de jugar.")
		return
	}
	defer w.Destroy()
	w.SetSize(900, 600, webview2.HintMin)
	showWindow.Call(uintptr(w.Window()), 3)
	w.Navigate(url)
	w.Run()
}

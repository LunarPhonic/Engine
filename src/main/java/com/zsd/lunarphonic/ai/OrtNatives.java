package com.zsd.lunarphonic.ai;

import ai.onnxruntime.OrtException;
import ai.onnxruntime.OrtSession;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URI;
import java.nio.channels.FileChannel;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

public final class OrtNatives {
    public static OrtBackend backend;

    private static final String ORT_VERSION = "1.26.0";

    private static final String MAVEN = "https://repo1.maven.org/maven2/";
    private static final String PY = "https://files.pythonhosted.org/packages/";

    private static final Pattern ORT_DLL = Pattern.compile("ai/onnxruntime/native/win-x64/[^/]+\\.dll");
    private static final Pattern NVIDIA_DLL = Pattern.compile("nvidia/[^/]+/bin/[^/]+\\.dll");

    private record Archive(String url, String sha256, Pattern dlls) {
        String fileName() {
            return url.substring(url.lastIndexOf('/') + 1);
        }
    }

    private static final List<Archive> CUDA = List.of(
            new Archive(MAVEN + "com/microsoft/onnxruntime/onnxruntime_gpu/" + ORT_VERSION
                    + "/onnxruntime_gpu-" + ORT_VERSION + ".jar", null, ORT_DLL),
            new Archive(PY + "30/a5/a515b7600ad361ea14bfa13fb4d6687abf500adc270f19e89849c0590492/nvidia_cuda_runtime_cu12-12.8.90-py3-none-win_amd64.whl",
                    "c0c6027f01505bfed6c3b21ec546f69c687689aad5f1a377554bc6ca4aa993a8", NVIDIA_DLL),
            new Archive(PY + "74/65/d9db5b0754559f6ed279c4a6cf1192dbf581f7d01e5d3d2882f577936049/nvidia_cublas_cu12-12.8.5.5-py3-none-win_amd64.whl",
                    "1e272895b82946b4db6f592d9080291fb60f78c9fe253a5c71ba5ebb74864c3e", NVIDIA_DLL),
            new Archive(PY + "7d/ec/ce1629f1e478bb5ccd208986b5f9e0316a78538dd6ab1d0484f012f8e2a1/nvidia_cufft_cu12-11.3.3.83-py3-none-win_amd64.whl",
                    "7a64a98ef2a7c47f905aaf8931b69a3a43f27c55530c698bb2ed7c75c0b42cb7", NVIDIA_DLL),
            new Archive(PY + "8f/62/235d0764e5c8038a4c419b733fbe6c939b2122e576f4ebd0e5413f1138fe/nvidia_cudnn_cu12-9.26.1.1-py3-none-win_amd64.whl",
                    "2851d729c89d6fbc18c8ce3915ec9fc82cea321beb951cc1a532aca05be3c2f6", NVIDIA_DLL));

    private static final List<Archive> DML = List.of(new Archive(MAVEN + "io/github/eduramiba/onnxruntime-directml/" + ORT_VERSION
                    + "/onnxruntime-directml-" + ORT_VERSION + ".jar", null, ORT_DLL));

    private OrtNatives() {}

    public static Path defaultRoot() {
        String local = System.getenv("LOCALAPPDATA");
        Path base = local != null ? Path.of(local) : Path.of(System.getProperty("user.home"), ".cache");
        return base.resolve("LunarPhonic").resolve("natives").resolve(ORT_VERSION);
    }

    public static OrtSession.SessionOptions prepSessionOptions() throws OrtException {
        OrtSession.SessionOptions options = new OrtSession.SessionOptions();
        switch (OrtNatives.backend) {
            case CUDA:
                options.addCUDA(0);
                break;
            case DIRECTML:
                options.setMemoryPatternOptimization(false);
                options.setExecutionMode(OrtSession.SessionOptions.ExecutionMode.SEQUENTIAL);
                options.addDirectML(0);
                break;
            case CPU:
        }
        return options;
    }

    public static OrtBackend select() {
        return backend = select(defaultRoot(), (file, done, total) -> {});
    }

    public static OrtBackend select(OrtSelectProgress progress) {
        return backend =  select(defaultRoot(), progress);
    }

    public static OrtBackend select(Path nativesRoot) {
        return backend =  select(nativesRoot, (file, done, total) -> {});
    }

    public static synchronized OrtBackend select(Path nativesRoot, OrtSelectProgress progress) {
        String os = System.getProperty("os.name").toLowerCase(Locale.ROOT);
        if (!os.startsWith("windows") || !System.getProperty("os.arch").equals("amd64")) {
            return backend = OrtBackend.CPU;
        }
        Path root = nativesRoot.toAbsolutePath();
        try {
            if (hasNvidiaDriver()) {
                install(root, "cuda", CUDA, progress);
                if (loadCuda(root.resolve("cuda")))
                    return backend = use(root.resolve("cuda"), OrtBackend.CUDA);
            }
            install(root, "dml", DML, progress);
            return backend = use(root.resolve("dml"), OrtBackend.DIRECTML);
        } catch (IOException e) {
            System.getLogger(OrtNatives.class.getName()).log(System.Logger.Level.WARNING, "GPU libraries unavailable, using CPU", e);
            return backend = OrtBackend.CPU;
        }
    }

    private static OrtBackend use(Path dir, OrtBackend backend) {
        System.setProperty("onnxruntime.native.path", dir.toString());
        return backend;
    }

    private static boolean hasNvidiaDriver() {
        try {
            System.loadLibrary("nvcuda");
            return true;
        } catch (UnsatisfiedLinkError e) {
            return false;
        }
    }

    private static boolean loadCuda(Path dir) {
        try (var files = Files.list(dir)) {
            for (String lib : List.of("cudart64_12", "cublasLt64_12", "cublas64_12", "cufft64_11")) {
                System.load(dir.resolve(lib + ".dll").toString());
            }

            var pending = new java.util.ArrayList<>(files.filter(p -> {
                String name = p.getFileName().toString().toLowerCase(Locale.ROOT);
                return name.startsWith("cudnn") && name.endsWith(".dll");
            }).toList());
            if (pending.isEmpty()) return false;

            // Keep going while each pass loads at least one more.
            while (pending.removeIf(OrtNatives::tryLoad) && !pending.isEmpty()) {}

            if (!pending.isEmpty()) {
                System.getLogger(OrtNatives.class.getName())
                        .log(System.Logger.Level.WARNING, "Could not load: " + pending);
            }
            return pending.isEmpty();
        } catch (IOException | UnsatisfiedLinkError e) {
            return false;
        }
    }

    private static boolean tryLoad(Path dll) {
        try {
            System.load(dll.toString());
            return true;
        } catch (UnsatisfiedLinkError e) {
            return false;
        }
    }

    private static void install(Path root, String name, List<Archive> archives, OrtSelectProgress progress) throws IOException {
        Path dir = Files.createDirectories(root.resolve(name));
        try (FileChannel channel = FileChannel.open(root.resolve(name + ".lock"),
                StandardOpenOption.CREATE, StandardOpenOption.WRITE);
             var lock = channel.lock()) {
            for (Archive archive : archives) {
                Path marker = dir.resolve(archive.fileName() + ".done");
                if (Files.exists(marker)) {
                    continue;
                }
                Path download = dir.resolve(archive.fileName() + ".part");
                try {
                    download(archive, download, progress);
                    extract(download, dir, archive.dlls());
                    Files.createFile(marker);
                } finally {
                    Files.deleteIfExists(download);
                }
            }
        }
    }

    private static void download(Archive archive, Path target, OrtSelectProgress progress) throws IOException {
        String algorithm = archive.sha256() != null ? "SHA-256" : "SHA-1";
        String expected = archive.sha256() != null ? archive.sha256() : fetchText(archive.url() + ".sha1");

        MessageDigest digest;
        try {
            digest = MessageDigest.getInstance(algorithm);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }

        HttpURLConnection connection = open(archive.url());
        long total = connection.getContentLengthLong();
        long done = 0;
        try (InputStream in = connection.getInputStream(); OutputStream out = Files.newOutputStream(target)) {
            byte[] buffer = new byte[1 << 20];
            for (int n; (n = in.read(buffer)) != -1; ) {
                out.write(buffer, 0, n);
                digest.update(buffer, 0, n);
                done += n;
                progress.update(archive.fileName(), done, total);
            }
        }

        if (!HexFormat.of().formatHex(digest.digest()).equalsIgnoreCase(expected)) {
            throw new IOException("Checksum mismatch: " + archive.fileName());
        }
    }

    private static String fetchText(String url) throws IOException {
        try (InputStream in = open(url).getInputStream()) {
            return new String(in.readAllBytes()).trim().split("\\s+")[0];
        }
    }

    private static HttpURLConnection open(String url) throws IOException {
        HttpURLConnection connection = (HttpURLConnection) URI.create(url).toURL().openConnection();
        connection.setConnectTimeout(15_000);
        connection.setReadTimeout(60_000);
        return connection;
    }

    private static void extract(Path archive, Path dir, Pattern wanted) throws IOException {
        int count = 0;
        try (ZipInputStream zip = new ZipInputStream(Files.newInputStream(archive))) {
            for (ZipEntry entry; (entry = zip.getNextEntry()) != null; ) {
                String path = entry.getName();
                if (!wanted.matcher(path).matches()) {
                    continue;
                }
                Path target = dir.resolve(path.substring(path.lastIndexOf('/') + 1));
                Files.copy(zip, target, StandardCopyOption.REPLACE_EXISTING);
                count++;
            }
        }
        if (count == 0) {
            throw new IOException("No DLLs found in " + archive.getFileName());
        }
    }
}
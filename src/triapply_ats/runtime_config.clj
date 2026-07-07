(ns triapply-ats.runtime-config)

(def default-http-port 4322)
(def default-storage-root "var/triapply-ats")

(defn parse-http-port [value]
  (let [port (parse-long value)]
    (cond
      (nil? port)
      (throw (ex-info "PORT must be an integer." {:value value}))

      (<= 1 port 65535)
      port

      :else
      (throw (ex-info "PORT must be between 1 and 65535." {:value value})))))

(defn http-port []
  (if-let [value (System/getenv "PORT")]
    (parse-http-port value)
    default-http-port))

(defn storage-root []
  (or (System/getenv "TRIAPPLY_ATS_STORAGE_ROOT")
      default-storage-root))

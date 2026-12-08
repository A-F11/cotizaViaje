variable "aws_region" {
  description = "Region de AWS"
  type        = string
  default     = "us-east-1"
}

variable "instance_type" {
  description = "Tipo de instancia EC2"
  type        = string
  default     = "t3.medium"
}

variable "key_name" {
  description = "Par de llaves EC2 existente"
  type        = string
}

variable "domain" {
  description = "Dominio DuckDNS que apunta al EC2"
  type        = string
}

variable "duckdns_token" {
  description = "Token de DuckDNS"
  type        = string
  sensitive   = true
  default     = ""
}

variable "admin_cidrs" {
  description = "CIDRs con acceso SSH; restringir a la IP del administrador en produccion"
  type        = list(string)
  default     = ["0.0.0.0/0"]
}

variable "jenkins_cidrs" {
  description = "CIDRs con acceso a Jenkins; debe permitir los webhooks de GitHub"
  type        = list(string)
  default     = ["0.0.0.0/0"]
}

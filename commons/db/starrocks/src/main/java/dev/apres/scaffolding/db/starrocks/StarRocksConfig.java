package dev.apres.scaffolding.db.starrocks;

import dev.apres.scaffolding.db.mysql.MySqlConfig;
import dev.apres.scaffolding.model.annotation.Model;

@Model(typeIdentifier = "starrocks")
// StarRocks used the MySQL protocol, and we are just using the MySQL driver
public interface StarRocksConfig extends MySqlConfig {}
